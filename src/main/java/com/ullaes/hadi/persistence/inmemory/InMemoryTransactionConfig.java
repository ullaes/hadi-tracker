package com.ullaes.hadi.persistence.inmemory;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

@Configuration
@ConditionalOnProperty(name = "hadi.storage.type", havingValue = "in-memory")
public class InMemoryTransactionConfig {

    @Bean
    public PlatformTransactionManager transactionManager() {
        return new AbstractPlatformTransactionManager() {
            @Override
            protected Object doGetTransaction() {
                return new Object();
            }

            @Override
            protected void doBegin(Object transaction, TransactionDefinition definition) {
                // no-op: in-memory storage does not need real transaction boundaries
            }

            @Override
            protected void doCommit(DefaultTransactionStatus status) {
                // no-op: in-memory storage is updated directly
            }

            @Override
            protected void doRollback(DefaultTransactionStatus status) {
                // no-op: rollback is not supported for in-memory storage
            }
        };
    }
}
