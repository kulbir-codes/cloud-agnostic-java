package com.kulbircodes.cloudagnostic.core;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Provider-agnostic pub/sub messaging abstraction. Implementations: AWS SNS, Azure Service Bus Topics, Kafka.
 */
public interface MessagingService {

    void publish(String topic, String message);

    void publish(String topic, String message, Map<String, String> attributes);

    void subscribe(String topic, Consumer<String> handler);

    void unsubscribe(String topic);
}
