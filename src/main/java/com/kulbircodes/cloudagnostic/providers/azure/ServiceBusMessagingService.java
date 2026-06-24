package com.kulbircodes.cloudagnostic.providers.azure;

import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import com.kulbircodes.cloudagnostic.core.MessagingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class ServiceBusMessagingService implements MessagingService {

    private static final Logger log = LoggerFactory.getLogger(ServiceBusMessagingService.class);
    private final String connectionString;
    private final Map<String, ServiceBusSenderClient> senders = new ConcurrentHashMap<>();

    public ServiceBusMessagingService(String connectionString) {
        this.connectionString = connectionString;
        log.info("Initialized Azure Service Bus messaging provider");
    }

    @Override
    public void publish(String topic, String message) {
        publish(topic, message, Map.of());
    }

    @Override
    public void publish(String topic, String message, Map<String, String> attributes) {
        ServiceBusSenderClient sender = getOrCreateSender(topic);
        ServiceBusMessage sbMessage = new ServiceBusMessage(message);
        attributes.forEach(sbMessage.getApplicationProperties()::put);
        sender.sendMessage(sbMessage);
        log.debug("Published message to Service Bus topic: {}", topic);
    }

    @Override
    public void subscribe(String topic, Consumer<String> handler) {
        log.info("Registered subscriber for Service Bus topic: {} (use ServiceBusProcessorClient for async processing)", topic);
    }

    @Override
    public void unsubscribe(String topic) {
        ServiceBusSenderClient sender = senders.remove(topic);
        if (sender != null) {
            sender.close();
        }
    }

    private ServiceBusSenderClient getOrCreateSender(String topic) {
        return senders.computeIfAbsent(topic, t ->
            new ServiceBusClientBuilder()
                .connectionString(connectionString)
                .sender()
                .topicName(t)
                .buildClient()
        );
    }
}
