package com.aryan.jobqueue.handler;

import org.springframework.stereotype.Component;

@Component
public class EmailJobHandler implements JobHandler {

    @Override
    public String getType() {
        return "EMAIL";
    }

    @Override
    public int getTMaxAttempts() {
        return 3;
    }

    @Override
    public void execute(String payload) throws Exception {
        System.out.println("Executing EMAIL job with payload: " + payload);
        Thread.sleep(1500); // simulate mail dispatch latency
    }
}
