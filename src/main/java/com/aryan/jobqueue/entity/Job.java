package com.aryan.jobqueue.entity;

import com.aryan.jobqueue.enums.JobStatus;
import com.aryan.jobqueue.util.AppConstants;
import jakarta.persistence.*;


import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
public class Job {

    // Unique identifier for every job.
    // Generated automatically by PostgreSQL.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "worker_id")
    private Worker worker;

    // Represents the type of job to execute.
    // Examples: EMAIL, PDF, IMAGE, DOCUMENT
    // The worker uses this field to decide which handler should process the job.
    @Column(nullable = false, length = 50)
    private String type;

    // Stores the actual data required to execute the job.
    // Payload is stored as JSON String because every job type
    // may require different input parameters.
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    // Current state of the job.
    // Life Cycle:
    // PENDING -> RUNNING -> COMPLETED
    //                     -> FAILED
    //                     -> DEAD
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status;

    // Number of times this job has already been executed.
    // Incremented after every failed execution.
    // Used together with maxAttempts to stop infinite retries.
    @Column(nullable = false)
    private Integer attempts;

    // Maximum number of retries allowed before marking
    // the job as permanently failed (DEAD).
    @Column(name = "max_attempts", nullable = false)
    private Integer maxAttempts;

    // Scheduler should execute this job only when:
    // Current Time >= runAfter
    // This field is also used for delayed execution
    // and will determine the execution order in our project.
    @Column(name = "run_after")
    private LocalDateTime runAfter;

    // Lease expiry time of the worker currently processing this job.
    // If the worker crashes before completing the job and the lease expires,
    // another worker can safely claim and execute the job again.
    @Column(name = "lease_expires_at")
    private LocalDateTime leaseExpiresAt;

    // Timestamp when the job was created.
    // Useful for auditing, monitoring and debugging.
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Timestamp of the most recent modification.
    // Updated whenever the job status or any important field changes.
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public Integer getAttempts() {
        return attempts;
    }

    public void setAttempts(Integer attempts) {
        this.attempts = attempts;
    }

    public Integer getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(Integer maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public LocalDateTime getRunAfter() {
        return runAfter;
    }

    public void setRunAfter(LocalDateTime runAfter) {
        this.runAfter = runAfter;
    }

    public LocalDateTime getLeaseExpiresAt() {
        return leaseExpiresAt;
    }

    public void setLeaseExpiresAt(LocalDateTime leaseExpiresAt) {
        this.leaseExpiresAt = leaseExpiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setWorker(Worker worker) {
        this.worker = worker;
    }

    // Create safe setStatus method, that itself handles if attempts is greater than maxAttempts,
    // then set status to DEAD, else set to the given status.
    public void setStatusSafe(JobStatus status) {
        if(this.attempts > this.maxAttempts) {
            this.status = JobStatus.DEAD;
        } else {
            this.status = status;
        }
    }

    public void resetData() {
        this.attempts += 1;
        if(this.attempts > this.maxAttempts) {
            this.status = JobStatus.DEAD;
        } else {
            this.status = JobStatus.PENDING;
        }
        this.worker = null;
        this.runAfter = LocalDateTime.now().plusSeconds(AppConstants.JOB_RESTART_GAP_SECONDS);
        this.leaseExpiresAt = null;
    }

}