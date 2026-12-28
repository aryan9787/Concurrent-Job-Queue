package com.aryan.jobqueue.controller;

import com.aryan.jobqueue.DTO.JobReviveRequest;
import com.aryan.jobqueue.entity.Job;
import com.aryan.jobqueue.service.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<java.util.List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        Job job = jobService.getJobById(id);
        if (job == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(job);
    }

    /**
     * Create a new job.
     */
    @PostMapping
    public ResponseEntity<Job> createJob(@RequestBody Job job) {

        Job savedJob = jobService.createJob(job);

        return new ResponseEntity<>(savedJob, HttpStatus.CREATED);
    }

    /**
     * Fetch the next available job.
     */
    @GetMapping("/next")
    public ResponseEntity<Job> getNextJob(@RequestParam Long workerId) {


        Job job = jobService.fetchNextJob(workerId);

        if (job == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(job);
    }

    /**
     * Marks a job as completed.
     */
    @PostMapping("/{id}/complete")
    public ResponseEntity<Job> completeJob(@PathVariable Long id) {

        Job completedJob = jobService.completeJob(id);

        return ResponseEntity.ok(completedJob);
    }


    /**
     * Marks a job as failed.
     */
    @PostMapping("/{id}/fail")
    public ResponseEntity<Job> failJob(@PathVariable Long id) {

        Job failedJob = jobService.failJob(id);

        return ResponseEntity.ok(failedJob);
    }

    /**
     * Marks a job as failed.
     */
    @PostMapping("/revive")
    public ResponseEntity<Job> ReviveJob(@RequestBody JobReviveRequest jobRR) {

        Job revivedJob = jobService.reviveJob(jobRR);

        return ResponseEntity.ok(revivedJob);
    }

    @PostMapping("/bulk")
    public ResponseEntity<java.util.List<Job>> createJobsBulk(@RequestBody java.util.List<Job> jobs) {
        java.util.List<Job> savedJobs = jobService.createJobsBulk(jobs);
        return new ResponseEntity<>(savedJobs, HttpStatus.CREATED);
    }
}