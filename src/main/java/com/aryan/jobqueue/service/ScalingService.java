package com.aryan.jobqueue.service;

import com.aryan.jobqueue.enums.JobStatus;
import com.aryan.jobqueue.enums.WorkerStatus;
import com.aryan.jobqueue.repository.JobRepository;
import com.aryan.jobqueue.repository.WorkerRepository;
import com.aryan.jobqueue.Workers.WorkerManager;
import com.aryan.jobqueue.util.AppConstants;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

// WHAT: Decides how many workers SHOULD exist right now, based on pending job load.
// WHY: This answers your Doubt 1 and 3 — instead of a one-time StartupRunner,
// this logic will be called REPEATEDLY (by a scheduler), so it can react to
// load changes at any point during the app's lifetime, not just at startup.
@Service
public class ScalingService {

    private final JobRepository jobRepository;
    private final WorkerRepository workerRepository;
    private final WorkerManager workerManager;

    private static final int JOBS_PER_WORKER = 5; // 1 worker handles ~5 pending jobs

    public ScalingService(JobRepository jobRepository, WorkerRepository workerRepository,
                          WorkerManager workerManager) {
        this.jobRepository = jobRepository;
        this.workerRepository = workerRepository;
        this.workerManager = workerManager;
    }

    // WHAT: Checks current load and starts more workers if needed.
    // WHY: This is the method the scheduler will call again and again —
    // this is what makes scaling "dynamic" instead of one-time.
    @Transactional
    public void evaluateAndScale() {

        long pendingJobs = jobRepository.countByStatus(JobStatus.PENDING);

        // WHAT: Only count workers that are ACTIVE — ignores zombie/DEAD workers.
        // WHY: This directly answers Doubt 2. A crashed worker's DB row still
        // exists, but RecoveryScheduler eventually marks it DEAD (based on
        // stale heartbeat). By only counting ACTIVE ones here, zombie rows
        // don't fool us into thinking we have more capacity than we really do.
        long activeWorkers = workerRepository.countByStatus(WorkerStatus.ACTIVE);

        long desiredWorkers = Math.min(AppConstants.MAX_WORKERS, (pendingJobs / JOBS_PER_WORKER) + 1);

        System.out.println("Scaling check → pending=" + pendingJobs
                + " active=" + activeWorkers + " desired=" + desiredWorkers);

        if (activeWorkers <= desiredWorkers) {
            long toStart = desiredWorkers - activeWorkers;
            for (int i = 0; i < toStart; i++) {
                workerManager.startWorker("worker-auto-" + System.currentTimeMillis());
            }
        } else {
            long extraWorkers = activeWorkers - desiredWorkers;

            List<Long> ids = workerRepository.findIdsByStatus(
                    WorkerStatus.ACTIVE, PageRequest.of(0, (int) extraWorkers));

            int updated = workerRepository.updateStatusByIds(ids, WorkerStatus.DRAINING);

            System.out.println("Extra idle workers detected: " + updated + ". Stopping them...");
        }
        // NOTE: scaling DOWN (stopping extra idle workers) is a separate
        // concern we can add later — starting with scale-up covers your
        // immediate doubt about "load badh gayi to kya hoga".
    }
}