package com.aryan.jobqueue.handler;

import org.springframework.stereotype.Component;

@Component
public class LogJobHandler implements JobHandler {

    @Override
    public String getType() {
        return "LOG";
    }

    @Override
    public int getTMaxAttempts() {
        return 5;
    }


    @Override
    public void execute(String payload) throws Exception {
        System.out.println("Executing LOG job with payload: " + payload);
        Thread.sleep(2000); // simulate work taking 2 seconds
    }
}