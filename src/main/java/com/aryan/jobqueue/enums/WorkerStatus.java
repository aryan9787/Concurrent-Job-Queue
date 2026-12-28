package com.aryan.jobqueue.enums;

public enum WorkerStatus {

    // Worker is healthy and can accept new jobs.
    ACTIVE,

    // Worker is shutting down gracefully.
    // It will finish its current job but won't accept new jobs.
    DRAINING,

    // Worker is no longer alive or responding.
    // Scheduler can reassign its unfinished jobs.
    DEAD

}