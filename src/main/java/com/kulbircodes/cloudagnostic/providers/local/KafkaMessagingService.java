package com.kulbircodes.cloudagnostic.providers.local;

import com.kulbircodes.cloudagnostic.core.MessagingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class KafkaMessagingService implements MessagingService {

    private static final Logger log = LoggerFactory.getLogger(KafkaMessagingService.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ConcurrentKafkaListenerContainerFactory<String, String> containerFactory;
    private final Map<String, ConcurrentMessageListenerContainer<String, String>> containers = new ConcurrentHashMap<>();

    public KafkaMessagingService(
            KafkaTemplate<String, String> kafkaTemplate,
            ConcurrentKafkaListenerContainerFactory<String, String> containerFactory) {
        this.kafkaTemplate = kafkaTemplate;
        this.containerFactory = containerFactory;
        log.info("Initialized Kafka messaging provider");
    }

    @Override
    public void publish(String topic, String message) {
        kafkaTemplate.send(topic, message);
        log.debug("Published message to Kafka topic: {}", topic);
    }

    @Override
    public void publish(String topic, String message, Map<String, String> attributes) {
        String key = attributes.getOrDefault("key", UUID.randomUUID().toString());
        kafkaTemplate.send(topic, key, message);
    }

    @Override
    public void subscribe(String topic, Consumer<String> handler) {
        ConcurrentMessageListenerContainer<String, String> container =
            containerFactory.createContainer(topic);
        container.setupMessageListener((MessageListener<String, String>) record ->
            handler.accept(record.value()));
        container.start();
        containers.put(topic, container);
        log.info("Subscribed to Kafka topic: {}", topic);
    }

    @Override
    public void unsubscribe(String topic) {
        ConcurrentMessageListenerContainer<String, String> container = containers.remove(topic);
        if (container != null) {
            container.stop();
            log.info("Unsubscribed from Kafka topic: {}", topic);
        }
    }
}
