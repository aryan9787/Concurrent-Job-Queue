package com.aryan.jobqueue.handler;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class HandlerRegistry {

    private final Map<String, JobHandler> handlers;

    // Spring automatically injects a List of ALL beans that implement JobHandler.
    // We convert that list into a Map<type, handler> for fast lookup.
    public HandlerRegistry(List<JobHandler> handlerList) {
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(JobHandler::getType, h -> h));
    }

    public JobHandler getHandler(String type) {
        JobHandler handler = handlers.get(type);
        if (handler == null) {
            throw new RuntimeException("No handler registered for job type: " + type);
        }
        return handler;
    }
}