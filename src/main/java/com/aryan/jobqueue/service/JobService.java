package com.aryan.jobqueue.service;

import com.aryan.jobqueue.DTO.JobReviveRequest;
import com.aryan.jobqueue.entity.Job;
import com.aryan.jobqueue.entity.Worker;
import com.aryan.jobqueue.enums.JobStatus;
import com.aryan.jobqueue.handler.HandlerRegistry;
import com.aryan.jobqueue.repository.JobRepository;
import com.aryan.jobqueue.repository.WorkerRepository;
import com.aryan.jobqueue.util.AppConstants;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final WorkerRepository workerRepository;
    private final HandlerRegistry handlerRegistry;

    public JobService(JobRepository jobRepository, WorkerRepository workerRepository, HandlerRegistry handlerRegistry) {
        this.jobRepository = jobRepository;
        this.workerRepository = workerRepository;
        this.handlerRegistry = handlerRegistry;
    }

    public java.util.List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id).orElse(null);
    }

    /**
     * Creates a new job.
     */
    public Job createJob(Job job) {

        job.setStatus(JobStatus.PENDING);
        job.setAttempts(0);
        job.setMaxAttempts(handlerRegistry.getHandler(job.getType()).getTMaxAttempts());
        job.setCreatedAt(LocalDateTime.now());
        job.setUpdatedAt(LocalDateTime.now());
        job.setRunAfter(LocalDateTime.now());
        return jobRepository.save(job);
    }

    /**
     * Returns the next runnable job.
     * If no job is available, returns null.
     */
    @Transactional
    public Job fetchNextJob(Long workerId) {

        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new RuntimeException("Worker not found"));

        Optional<Job> optionalJob = jobRepository.findAndLockNextJob(
                JobStatus.PENDING.name(),
                LocalDateTime.now()
        );

        if (optionalJob.isEmpty()) {
            return null;
        }

        Job job = optionalJob.get();

        // Reserve the job
        job.setStatus(JobStatus.RUNNING);
        job.setWorker(worker);

        long attempts = job.getAttempts() + 1;

        // Worker gets this job for next 30 seconds
        job.setLeaseExpiresAt(LocalDateTime.now().plusSeconds(AppConstants.JOB_LEASE_SECONDS * attempts));

        job.setUpdatedAt(LocalDateTime.now());

        return jobRepository.save(job);
    }

    /**
     * Marks a job as COMPLETED after successful execution.
     */
    @Transactional
    public Job completeJob(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Job finished successfully
        job.setStatus(JobStatus.COMPLETED);

        // Worker has released the lease
        job.setLeaseExpiresAt(null);

        job.setWorker(null);

        // Update modification timestamp
        job.setUpdatedAt(LocalDateTime.now());

        return jobRepository.save(job);
    }


    /**
     * Marks a job as FAILED or schedules it for retry.
     */
    @Transactional
    public Job failJob(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Increase execution attempts
        job.setAttempts(job.getAttempts() + 1);

        if (job.getAttempts() >= job.getMaxAttempts()) {

            // Maximum retries reached
            job.setStatus(JobStatus.FAILED);

        } else {

            // Retry later
            job.setStatus(JobStatus.PENDING);

            long attempts = job.getAttempts();

            // Retry after 30 seconds
            job.setRunAfter(LocalDateTime.now().plusSeconds(AppConstants.JOB_RETRY_DELAY_SECONDS * attempts));
        }

        // Worker releases the lease
        job.setLeaseExpiresAt(null);

        // Update timestamp
        job.setUpdatedAt(LocalDateTime.now());

        return jobRepository.save(job);
    }

    public Job reviveJob(JobReviveRequest jobRR) {

        Job job = jobRepository.findById(jobRR.getId())
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Job finished successfully
        job.setStatus(JobStatus.PENDING);

        // Worker has released the lease
        job.setLeaseExpiresAt(null);

        // Update modification timestamp
        job.setUpdatedAt(LocalDateTime.now());

        job.setAttempts(0);
        job.setPayload(jobRR.getPayload());
        job.setType(jobRR.getType());

        return jobRepository.save(job);
    }

    @Transactional
    public java.util.List<Job> createJobsBulk(java.util.List<Job> jobs) {
        for (Job job : jobs) {
            job.setStatus(JobStatus.PENDING);
            job.setAttempts(0);
            job.setMaxAttempts(handlerRegistry.getHandler(job.getType()).getTMaxAttempts());
            job.setCreatedAt(LocalDateTime.now());
            job.setUpdatedAt(LocalDateTime.now());
            job.setRunAfter(LocalDateTime.now());
        }
        return jobRepository.saveAll(jobs);
    }
}