package com.aryan.jobqueue.util;

public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    // ============================================
    // Worker Configuration
    // ============================================
    
    // Maximum concurrent workers and thread pool size.
    public static final int MAX_WORKERS = 10;

    // Worker is considered DEAD if no heartbeat
    // is received within this duration.
    public static final int HEARTBEAT_TIMEOUT_SECONDS = 60;

    // Worker sends heartbeat every 30 seconds.
    public static final int HEARTBEAT_INTERVAL_SECONDS = 30;


    // ============================================
    // Job Configuration
    // ============================================

    // Maximum time a worker owns a job.
    public static final int JOB_LEASE_SECONDS = 60; // 1 minutes

    // Retry after this many seconds.
    public static final int JOB_RETRY_DELAY_SECONDS = 30;

    // Retry after this many seconds if the job is marked as DEAD.
    public static final int JOB_RESTART_GAP_SECONDS = 30;


    // ============================================
    // Scheduler Configuration
    // ============================================

    public static final long RECOVERY_SCHEDULER_INTERVAL = 30000L;
}