package com.aryan.jobqueue.config;

import com.aryan.jobqueue.util.AppConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// WHAT: A configuration class whose job is to define Beans that don't
// naturally fit under @Component/@Service/@Repository (like framework/library objects).
// WHY: ExecutorService is a plain Java class, not something we wrote ourselves,
// so we can't just annotate it with @Component. @Configuration + @Bean is how
// we tell Spring "create this object once, and manage it as a Bean anyway."
@Configuration
public class ExecutorConfig {

    // WHAT: Creates a pool of reusable background threads.
    // WHY: Creating a brand new OS-level Thread every time a worker needs to run
    // is expensive and doesn't scale. A thread pool creates a fixed set of
    // threads ONCE, and reuses them for every task submitted to it — much cheaper.
    // This single Bean will be shared by the whole application (only one pool exists),
    // so every WorkerThread we submit runs on one of these same threads.
    @Bean
    public ExecutorService executorService() {
        // WHAT: A fixed-size pool matching our max worker limit.
        return Executors.newFixedThreadPool(AppConstants.MAX_WORKERS);
    }
}