package com.aryan.jobqueue.scheduler;

import com.aryan.jobqueue.service.ScalingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// WHAT: Periodically triggers the scaling check.
// WHY: This directly solves Doubt 1 — instead of StartupRunner's one-time
// call, @Scheduled makes Spring call this method again and again, forever,
// for as long as the application is running. This is the actual mechanism
// that makes worker creation "dynamic" rather than fixed at startup.
@Component
public class ScalingScheduler {

    private final ScalingService scalingService;

    public ScalingScheduler(ScalingService scalingService) {
        this.scalingService = scalingService;
    }

    // WHAT: Runs this method every 15 seconds, automatically, forever.
    // WHY: fixedRate means Spring doesn't wait for us to call it — it's
    // built into the framework, the same @Scheduled pattern your existing
    // RecoveryScheduler already uses.
    @Scheduled(fixedRate = 15000)
    public void checkAndScale() {
        scalingService.evaluateAndScale();
    }
}