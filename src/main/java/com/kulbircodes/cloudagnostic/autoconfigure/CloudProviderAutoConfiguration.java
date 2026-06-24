package com.kulbircodes.cloudagnostic.autoconfigure;

import com.kulbircodes.cloudagnostic.core.*;
import com.kulbircodes.cloudagnostic.factory.CloudServiceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CloudProperties.class)
public class CloudProviderAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(CloudProviderAutoConfiguration.class);

    @Bean
    @ConditionalOnMissingBean
    public CloudServiceFactory cloudServiceFactory(CloudProperties properties) {
        return new CloudServiceFactory(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public StorageService storageService(CloudServiceFactory factory) {
        StorageService service = factory.createStorageService();
        log.info("Auto-configured StorageService: {}", service.getClass().getSimpleName());
        return service;
    }

    @Bean
    @ConditionalOnMissingBean
    public MessagingService messagingService(CloudServiceFactory factory) {
        MessagingService service = factory.createMessagingService();
        log.info("Auto-configured MessagingService: {}", service.getClass().getSimpleName());
        return service;
    }

    @Bean
    @ConditionalOnMissingBean
    public QueueService queueService(CloudServiceFactory factory) {
        QueueService service = factory.createQueueService();
        log.info("Auto-configured QueueService: {}", service.getClass().getSimpleName());
        return service;
    }
}
