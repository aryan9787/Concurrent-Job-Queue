package com.aryan.jobqueue.handler;

import org.springframework.stereotype.Component;

@Component
public class ImageJobHandler implements JobHandler {

    @Override
    public String getType() {
        return "IMAGE";
    }

    @Override
    public int getTMaxAttempts() {
        return 3;
    }

    @Override
    public void execute(String payload) throws Exception {
        System.out.println("Executing IMAGE job with payload: " + payload);
        Thread.sleep(2500); // simulate image processing latency
    }
}
