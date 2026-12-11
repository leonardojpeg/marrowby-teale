package com.marrowbyteale.common.startup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Runs every {@link StartupTask} once all singletons exist. That is still inside the context refresh, before the
 * embedded web server starts, so a failing task fails the start and no request ever sees half-seeded data.
 */
@Component
public class StartupTasks implements SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(StartupTasks.class);

    private final ObjectProvider<StartupTask> tasks;
    private final TransactionTemplate transactionTemplate;

    public StartupTasks(ObjectProvider<StartupTask> tasks, PlatformTransactionManager transactionManager) {
        this.tasks = tasks;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public void afterSingletonsInstantiated() {
        tasks.orderedStream().forEach(task -> {
            log.info("Startup task {}", task.getClass().getSimpleName());
            transactionTemplate.executeWithoutResult(status -> task.run());
        });
    }
}
