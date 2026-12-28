package com.aryan.jobqueue.handler;

public interface JobHandler {

    // Which job "type" this handler is responsible for.
    // Example: "EMAIL", "LOG", "PDF"
    String getType();

    int getTMaxAttempts();

    // Actual execution logic for this job type.
    // Receives the raw JSON payload string stored in the job.
    // Should throw an exception if execution fails, so the
    // WorkerThread knows to call failJob() instead of completeJob().
    void execute(String payload) throws Exception;
}