package com.aryan.jobqueue.service;

import com.aryan.jobqueue.entity.Job;
import com.aryan.jobqueue.entity.Worker;
import com.aryan.jobqueue.enums.JobStatus;
import com.aryan.jobqueue.enums.WorkerStatus;
import com.aryan.jobqueue.repository.JobRepository;
import com.aryan.jobqueue.repository.WorkerRepository;
import com.aryan.jobqueue.util.AppConstants;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecoveryService
{
    private final JobRepository jobRepository;
    private final WorkerRepository workerRepository;

    public RecoveryService(JobRepository jobRepository, WorkerRepository workerRepository) {
        this.jobRepository = jobRepository;
        this.workerRepository = workerRepository;
    }

    /**
     * Recover jobs belonging to workers
     * that are no longer alive.
     */
    @Transactional
    public void recoverDeadWorkers() {
        LocalDateTime now = LocalDateTime.now();
        List<Worker> deadWorkers = workerRepository.findByLastHeartbeatBefore(now.minusSeconds(AppConstants.HEARTBEAT_TIMEOUT_SECONDS));
        // For each dead worker, find their RUNNING jobs and reset them to PENDING
        for (Worker deadWorker : deadWorkers) {
            List<Job> runningJobs = jobRepository.findByWorkerAndStatus(deadWorker, JobStatus.RUNNING);
            for (Job job : runningJobs) {
                job.resetData();
                jobRepository.save(job);
            }
            // Mark the dead worker as inactive.
            deadWorker.setStatus(WorkerStatus.DEAD);
            workerRepository.save(deadWorker);
        }
    }

    /**
     * Recover jobs whose lease has expired.
     */
    @Transactional
    public void recoverDeadlockJobs() {

        LocalDateTime now = LocalDateTime.now();
        List<Job> runningJobs = jobRepository.findByStatus(JobStatus.RUNNING);
        for (Job job : runningJobs) {
            if (job.getLeaseExpiresAt() != null && job.getLeaseExpiresAt().isBefore(now)) {
                job.resetData();
                jobRepository.save(job);
            }
        }
    }
}