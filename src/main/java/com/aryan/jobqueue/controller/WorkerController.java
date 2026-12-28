package com.aryan.jobqueue.controller;

import com.aryan.jobqueue.DTO.WorkerRegisterRequest;
import com.aryan.jobqueue.entity.Worker;
import com.aryan.jobqueue.service.WorkerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/workers")
public class WorkerController {

    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @GetMapping
    public ResponseEntity<java.util.List<Worker>> getAllWorkers() {
        return ResponseEntity.ok(workerService.getAllWorkers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Worker> getWorkerById(@PathVariable Long id) {
        Worker worker = workerService.getWorkerById(id);
        if (worker == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(worker);
    }

    @PostMapping("/register")
    public ResponseEntity<Worker> registerWorker(
            @RequestBody WorkerRegisterRequest request) {

        Worker worker = workerService.registerWorker(request);

        return new ResponseEntity<>(worker, HttpStatus.CREATED);
    }

    /**
     * Heartbeat endpoint.
     * Workers periodically call this API to indicate
     * they are still alive.
     */
    @PostMapping("/{id}/heartbeat")
    public ResponseEntity<Worker> heartbeat(@PathVariable Long id) {

        Worker worker = workerService.heartbeat(id);

        return ResponseEntity.ok(worker);
    }
}