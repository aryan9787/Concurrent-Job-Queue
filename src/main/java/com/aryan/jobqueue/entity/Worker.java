package com.aryan.jobqueue.entity;

import com.aryan.jobqueue.enums.WorkerStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workers")
public class Worker {

    // Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // In Worker.java
    @JsonIgnore
    @OneToMany(mappedBy = "worker")
    private List<Job> jobs = new ArrayList<>();

    // Name of the machine/server where worker is running
    @Column(nullable = false, length = 100)
    private String hostname;

    // Current state of worker
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkerStatus status;

    // Last time worker informed the server that it is alive
    @Column(name = "last_heartbeat", nullable = false)
    private LocalDateTime lastHeartbeat;

    // Worker registration time
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Last modification time
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Worker() {
    }

    public List<Job> getJobs() {
        return jobs;
    }

    public void setJobs(List<Job> jobs) {
        this.jobs = jobs;
    }

    public Long getId() {
        return id;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public WorkerStatus getStatus() {
        return status;
    }

    public void setStatus(WorkerStatus status) {
        this.status = status;
    }

    public LocalDateTime getLastHeartbeat() {
        return lastHeartbeat;
    }

    public void setLastHeartbeat(LocalDateTime lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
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
}