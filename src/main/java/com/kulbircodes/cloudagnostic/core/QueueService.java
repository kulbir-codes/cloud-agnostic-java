package com.kulbircodes.cloudagnostic.core;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Provider-agnostic queue abstraction. Implementations: AWS SQS, Azure Service Bus Queues, ActiveMQ.
 */
public interface QueueService {

    void send(String queueName, String message);

    void send(String queueName, String message, Map<String, String> attributes);

    List<String> receive(String queueName, int maxMessages, int waitTimeSeconds);

    void acknowledge(String queueName, String receiptHandle);

    void listen(String queueName, Consumer<String> handler);

    long queueSize(String queueName);
}
