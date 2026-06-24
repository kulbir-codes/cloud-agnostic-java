package com.kulbircodes.cloudagnostic.providers.aws;

import com.kulbircodes.cloudagnostic.core.MessagingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class SnsMessagingService implements MessagingService {

    private static final Logger log = LoggerFactory.getLogger(SnsMessagingService.class);
    private final SnsClient snsClient;
    private final Map<String, String> topicArnMap;
    private final Map<String, Consumer<String>> subscribers = new ConcurrentHashMap<>();

    public SnsMessagingService(SnsClient snsClient, Map<String, String> topicArnMap) {
        this.snsClient = snsClient;
        this.topicArnMap = topicArnMap;
        log.info("Initialized AWS SNS messaging provider");
    }

    @Override
    public void publish(String topic, String message) {
        publish(topic, message, Map.of());
    }

    @Override
    public void publish(String topic, String message, Map<String, String> attributes) {
        String topicArn = resolveTopicArn(topic);

        Map<String, MessageAttributeValue> snsAttributes = attributes.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> MessageAttributeValue.builder()
                    .dataType("String")
                    .stringValue(e.getValue())
                    .build()
            ));

        snsClient.publish(PublishRequest.builder()
            .topicArn(topicArn)
            .message(message)
            .messageAttributes(snsAttributes)
            .build());

        log.debug("Published message to SNS topic: {}", topic);
    }

    @Override
    public void subscribe(String topic, Consumer<String> handler) {
        subscribers.put(topic, handler);
        log.info("Registered subscriber for topic: {} (use SQS subscription for pull-based delivery)", topic);
    }

    @Override
    public void unsubscribe(String topic) {
        subscribers.remove(topic);
    }

    private String resolveTopicArn(String topic) {
        String arn = topicArnMap.get(topic);
        if (arn == null) {
            throw new IllegalArgumentException("No ARN mapping found for topic: " + topic);
        }
        return arn;
    }
}
