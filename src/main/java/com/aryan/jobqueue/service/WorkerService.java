package com.aryan.jobqueue.service;

import com.aryan.jobqueue.DTO.WorkerRegisterRequest;
import com.aryan.jobqueue.entity.Worker;
import com.aryan.jobqueue.enums.WorkerStatus;
import com.aryan.jobqueue.repository.WorkerRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class WorkerService {

    private final WorkerRepository workerRepository;

    public WorkerService(WorkerRepository workerRepository) {
        this.workerRepository = workerRepository;
    }

    public java.util.List<Worker> getAllWorkers() {
        return workerRepository.findAll();
    }

    public Worker getWorkerById(Long id) {
        return workerRepository.findById(id).orElse(null);
    }

    public Worker registerWorker(WorkerRegisterRequest request) {

        Worker worker = new Worker();

        // Store machine name
        worker.setHostname(request.getHostname());

        // Newly registered workers are always ACTIVE
        worker.setStatus(WorkerStatus.ACTIVE);

        // Worker just checked in
        worker.setLastHeartbeat(LocalDateTime.now());

        // Registration time
        worker.setCreatedAt(LocalDateTime.now());

        // Initial update time
        worker.setUpdatedAt(LocalDateTime.now());

        return workerRepository.save(worker);
    }

    /**
     * Updates the heartbeat timestamp of a worker.
     * This tells the server that the worker is still alive.
     */
    public Worker heartbeat(Long workerId) {

        // Find worker by its ID
        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new RuntimeException("Worker not found"));

        // Update last heartbeat time
        worker.setLastHeartbeat(LocalDateTime.now());

        // Update last modified timestamp
        worker.setUpdatedAt(LocalDateTime.now());

        // Save updated worker
        return workerRepository.save(worker);
    }

    /**
     * Updates the heartbeat timestamp of a worker.
     * This tells the server that the worker is still alive.
     */
    public boolean isWorkerActive(Long workerId) {

        // Find worker by its ID
        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new RuntimeException("Worker not found"));

        // Update last heartbeat time
        return worker.getStatus() == WorkerStatus.ACTIVE;
    }
}