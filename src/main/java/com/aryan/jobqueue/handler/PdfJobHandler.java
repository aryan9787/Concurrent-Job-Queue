package com.aryan.jobqueue.handler;

import org.springframework.stereotype.Component;

@Component
public class PdfJobHandler implements JobHandler {

    @Override
    public String getType() {
        return "PDF";
    }

    @Override
    public int getTMaxAttempts() {
        return 3;
    }

    @Override
    public void execute(String payload) throws Exception {
        System.out.println("Executing PDF job with payload: " + payload);
        Thread.sleep(3000); // simulate PDF compilation latency
    }
}
