package com.aryan.jobqueue.Workers;

import com.aryan.jobqueue.entity.Job;
import com.aryan.jobqueue.handler.HandlerRegistry;
import com.aryan.jobqueue.handler.JobHandler;
import com.aryan.jobqueue.service.JobService;
import com.aryan.jobqueue.service.WorkerService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

// WHAT: This class represents the actual "brain" of one worker.
// WHY: We need something that keeps running in the background, continuously
// looking for jobs and executing them — without needing a human to call any API.
public class WorkerThread implements Runnable {

    private final Long workerId;
    private final JobService jobService;
    private final WorkerService workerService;
    private final HandlerRegistry handlerRegistry;

    private volatile boolean running = true;

    // WHAT: A separate, dedicated scheduler just for sending heartbeats.
    // WHY: The main loop below BLOCKS while a job is executing (handler.execute()
    // can take seconds or even minutes). If heartbeat was only sent inside that
    // loop, a long-running job would starve the heartbeat, and RecoveryScheduler
    // would wrongly think this worker crashed. By giving heartbeat its OWN thread,
    // it keeps firing on a fixed schedule no matter how busy the job-processing
    // thread is doing actual work.
    private ScheduledExecutorService heartbeatExecutor;

    public WorkerThread(Long workerId, JobService jobService,
                        WorkerService workerService, HandlerRegistry handlerRegistry) {
        this.workerId = workerId;
        this.jobService = jobService;
        this.workerService = workerService;
        this.handlerRegistry = handlerRegistry;
    }

    @Override
    public void run() {

        // WHAT: Start a separate thread that calls heartbeat() every 30 seconds,
        // completely independent of whatever the main job loop is doing.
        // WHY: This directly solves the long-job problem — even if a job takes
        // 10 minutes inside handler.execute(), this scheduled task fires on its
        // own clock and keeps the worker looking "alive" to RecoveryScheduler.
        heartbeatExecutor = Executors.newSingleThreadScheduledExecutor();
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            try {
                workerService.heartbeat(workerId);
            } catch (Exception e) {
                // WHAT: If a heartbeat call fails (e.g. DB hiccup), don't crash
                // this scheduler — just log it and let the next scheduled
                // attempt (30s later) try again.
                System.out.println("Heartbeat failed for worker " + workerId + ": " + e.getMessage());
            }
        }, 0, 30, TimeUnit.SECONDS);
        // 0  = start immediately (first heartbeat sent right away)
        // 30 = repeat every 30 seconds after that, forever, until we shut this down

        // WHAT: The main loop that fetches and executes jobs.
        // WHY: This is unchanged in purpose — the ONLY change is that the
        // heartbeat() call has been REMOVED from here, since it now runs
        // independently above.
        while (running) {
            try {
                if( !workerService.isWorkerActive(workerId) ) {
                    System.out.println("Worker " + workerId + " is no longer active. Stopping...");
                    running = false;
                    break;
                }
                Job job = jobService.fetchNextJob(workerId);

                if (job == null) {
                    Thread.sleep(3000);
                    continue;
                }

                JobHandler handler = handlerRegistry.getHandler(job.getType());

                try {
                    // WHAT: This can take however long it takes — 2 seconds or
                    // 10 minutes — the heartbeat above keeps firing regardless.
                    handler.execute(job.getPayload());
                    jobService.completeJob(job.getId());
                    System.out.println("Worker " + workerId + " completed job " + job.getId());

                } catch (Exception ex) {
                    jobService.failJob(job.getId());
                    System.out.println("Worker " + workerId + " failed job " + job.getId() + ": " + ex.getMessage());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;

            } catch (Exception e) {
                System.out.println("Worker " + workerId + " encountered an error: " + e.getMessage());
            }
        }

        // WHAT: Once the main loop exits (worker stopping), shut down the
        // heartbeat scheduler too.
        // WHY: Otherwise this extra thread would keep running forever in the
        // background even after the worker has logically stopped — a leak.
        heartbeatExecutor.shutdownNow();
    }

    // WHAT: Allows some other part of the app to stop this worker gracefully.
    public void stop() {
        running = false;
    }
}