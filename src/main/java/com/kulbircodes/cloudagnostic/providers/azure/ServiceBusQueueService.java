package com.kulbircodes.cloudagnostic.providers.azure;

import com.azure.messaging.servicebus.*;
import com.kulbircodes.cloudagnostic.core.QueueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ServiceBusQueueService implements QueueService {

    private static final Logger log = LoggerFactory.getLogger(ServiceBusQueueService.class);
    private final String connectionString;

    public ServiceBusQueueService(String connectionString) {
        this.connectionString = connectionString;
        log.info("Initialized Azure Service Bus queue provider");
    }

    @Override
    public void send(String queueName, String message) {
        send(queueName, message, Map.of());
    }

    @Override
    public void send(String queueName, String message, Map<String, String> attributes) {
        try (ServiceBusSenderClient sender = new ServiceBusClientBuilder()
                .connectionString(connectionString)
                .sender()
                .queueName(queueName)
                .buildClient()) {

            ServiceBusMessage sbMessage = new ServiceBusMessage(message);
            attributes.forEach(sbMessage.getApplicationProperties()::put);
            sender.sendMessage(sbMessage);
            log.debug("Sent message to Service Bus queue: {}", queueName);
        }
    }

    @Override
    public List<String> receive(String queueName, int maxMessages, int waitTimeSeconds) {
        try (ServiceBusReceiverClient receiver = new ServiceBusClientBuilder()
                .connectionString(connectionString)
                .receiver()
                .queueName(queueName)
                .buildClient()) {

            List<String> messages = new ArrayList<>();
            receiver.receiveMessages(maxMessages).forEach(msg -> {
                messages.add(msg.getBody().toString());
                receiver.complete(msg);
            });
            return messages;
        }
    }

    @Override
    public void acknowledge(String queueName, String receiptHandle) {
        log.debug("Azure Service Bus uses auto-complete; explicit ack is a no-op");
    }

    @Override
    public void listen(String queueName, Consumer<String> handler) {
        ServiceBusProcessorClient processor = new ServiceBusClientBuilder()
            .connectionString(connectionString)
            .processor()
            .queueName(queueName)
            .processMessage(context -> handler.accept(context.getMessage().getBody().toString()))
            .processError(context -> log.error("Error processing queue {}: {}",
                queueName, context.getException().getMessage()))
            .buildProcessorClient();

        processor.start();
        log.info("Started listener for Service Bus queue: {}", queueName);
    }

    @Override
    public long queueSize(String queueName) {
        log.warn("Queue size not directly available via Service Bus client SDK; use Azure Management API");
        return -1;
    }
}
