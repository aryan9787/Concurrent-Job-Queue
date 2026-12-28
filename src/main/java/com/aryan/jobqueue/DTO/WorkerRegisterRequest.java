package com.aryan.jobqueue.DTO;

public class WorkerRegisterRequest {
    // Machine name of the worker.
    // Helps identify which server/process is executing jobs.
    private String hostname;

    public WorkerRegisterRequest() {
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }
}
