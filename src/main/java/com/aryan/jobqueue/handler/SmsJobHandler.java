package com.aryan.jobqueue.handler;

import org.springframework.stereotype.Component;

@Component
public class SmsJobHandler implements JobHandler {

    @Override
    public String getType() {
        return "SMS";
    }

    @Override
    public int getTMaxAttempts() {
        return 3;
    }

    @Override
    public void execute(String payload) throws Exception {
        System.out.println("Executing SMS job with payload: " + payload);
        Thread.sleep(1000); // simulate SMS gateway dispatch latency
    }
}
