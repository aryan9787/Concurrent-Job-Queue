package com.aryan.jobqueue.Workers;

import com.aryan.jobqueue.Workers.WorkerThread;
import com.aryan.jobqueue.entity.Worker;
import com.aryan.jobqueue.handler.HandlerRegistry;
import com.aryan.jobqueue.service.JobService;
import com.aryan.jobqueue.service.WorkerService;
import com.aryan.jobqueue.DTO.WorkerRegisterRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

// WHAT: This class is responsible for creating and tracking worker threads.
// WHY: Something needs to decide "start a new worker" and actually wire together
// the registration (DB) + the WorkerThread (actual logic) + the thread pool
// (where it physically runs). WorkerManager is that central coordinator.
@Component
public class WorkerManager {

    private final JobService jobService;
    private final WorkerService workerService;
    private final HandlerRegistry handlerRegistry;
    private final ExecutorService executorService;

    // WHAT: Keeps track of every WorkerThread we've started.
    // WHY: We'll need this list later (Section 12 - Scaling) to know how many
    // workers currently exist, and to be able to stop specific ones.
    private final List<WorkerThread> activeWorkers = new ArrayList<>();

    public WorkerManager(JobService jobService, WorkerService workerService,
                         HandlerRegistry handlerRegistry, ExecutorService executorService) {
        this.jobService = jobService;
        this.workerService = workerService;
        this.handlerRegistry = handlerRegistry;
        this.executorService = executorService;
    }

    // WHAT: Starts one new worker — registers it in the DB, then runs it on a thread.
    // WHY: This is the single entry point for "bring a new worker online",
    // whether called at startup (Section G) or later dynamically (Section 12).
    public void startWorker(String hostname) {

        // WHAT: Build the registration request the same way an external
        // client would when calling POST /workers/register.
        // WHY: We reuse the existing WorkerService logic instead of duplicating
        // "how to create a worker row" — a worker started internally should be
        // registered exactly the same way as one registered via the API.
        WorkerRegisterRequest request = new WorkerRegisterRequest();
        request.setHostname(hostname);

        // WHAT: Actually insert the worker into the workers table.
        // WHY: WorkerThread needs a real workerId (from the DB) before it can
        // start claiming jobs and sending heartbeats tied to that id.
        Worker worker = workerService.registerWorker(request);

        // WHAT: Create the actual task object that will run in a loop.
        // WHY: This is just building the object — it does NOT start running yet.
        // Nothing happens until we submit it to the executor below.
        WorkerThread workerThread = new WorkerThread(
                worker.getId(), jobService, workerService, handlerRegistry
        );

        // WHAT: Remember this worker so we can manage/stop it later.
        activeWorkers.add(workerThread);

        // WHAT: Hand this task off to the thread pool to actually start running it.
        // WHY: submit() grabs a free thread from the pool and starts executing
        // workerThread.run() on it, in the background, without blocking this method.
        executorService.submit(workerThread);

        System.out.println("Started worker: " + hostname + " (id=" + worker.getId() + ")");
    }
}