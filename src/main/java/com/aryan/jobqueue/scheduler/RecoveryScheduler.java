package com.aryan.jobqueue.scheduler;

import com.aryan.jobqueue.service.RecoveryService;
import com.aryan.jobqueue.util.AppConstants;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RecoveryScheduler {

    private final RecoveryService recoveryService;

    public RecoveryScheduler(RecoveryService recoveryService) {
        this.recoveryService = recoveryService;
    }

    /**
     * Runs every 30 seconds.
     *
     * Finds workers that have stopped sending heartbeats
     * and recovers the jobs they were executing.
     */
    @Scheduled(fixedRate = AppConstants.RECOVERY_SCHEDULER_INTERVAL)
    public void recoverDeadWorkers() {

        System.out.println("Running Dead Worker Recovery...");

        recoveryService.recoverDeadWorkers();
    }

    /**
     * Runs every 30 seconds.
     *
     * Finds jobs whose lease has expired.
     * These jobs are considered abandoned and
     * are moved back to the queue.
     */
    @Scheduled(fixedRate = AppConstants.RECOVERY_SCHEDULER_INTERVAL)
    public void recoverDeadlockJobs() {

        System.out.println("Running Deadlock Job Recovery...");

        recoveryService.recoverDeadlockJobs();
    }
}