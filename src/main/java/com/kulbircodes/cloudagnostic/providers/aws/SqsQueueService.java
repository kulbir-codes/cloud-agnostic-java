package com.kulbircodes.cloudagnostic.providers.aws;

import com.kulbircodes.cloudagnostic.core.QueueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class SqsQueueService implements QueueService {

    private static final Logger log = LoggerFactory.getLogger(SqsQueueService.class);
    private final SqsClient sqsClient;
    private final Map<String, String> queueUrlMap;
    private final Map<String, Consumer<String>> listeners = new ConcurrentHashMap<>();
    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(2);

    public SqsQueueService(SqsClient sqsClient, Map<String, String> queueUrlMap) {
        this.sqsClient = sqsClient;
        this.queueUrlMap = queueUrlMap;
        log.info("Initialized AWS SQS queue provider");
    }

    @Override
    public void send(String queueName, String message) {
        send(queueName, message, Map.of());
    }

    @Override
    public void send(String queueName, String message, Map<String, String> attributes) {
        String queueUrl = resolveQueueUrl(queueName);

        Map<String, MessageAttributeValue> sqsAttributes = attributes.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> MessageAttributeValue.builder()
                    .dataType("String")
                    .stringValue(e.getValue())
                    .build()
            ));

        sqsClient.sendMessage(SendMessageRequest.builder()
            .queueUrl(queueUrl)
            .messageBody(message)
            .messageAttributes(sqsAttributes)
            .build());

        log.debug("Sent message to SQS queue: {}", queueName);
    }

    @Override
    public List<String> receive(String queueName, int maxMessages, int waitTimeSeconds) {
        String queueUrl = resolveQueueUrl(queueName);

        ReceiveMessageResponse response = sqsClient.receiveMessage(
            ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(maxMessages)
                .waitTimeSeconds(waitTimeSeconds)
                .build()
        );

        return response.messages().stream()
            .map(Message::body)
            .toList();
    }

    @Override
    public void acknowledge(String queueName, String receiptHandle) {
        String queueUrl = resolveQueueUrl(queueName);
        sqsClient.deleteMessage(DeleteMessageRequest.builder()
            .queueUrl(queueUrl)
            .receiptHandle(receiptHandle)
            .build());
    }

    @Override
    public void listen(String queueName, Consumer<String> handler) {
        listeners.put(queueName, handler);
        executor.scheduleWithFixedDelay(() -> {
            try {
                List<String> messages = receive(queueName, 10, 20);
                messages.forEach(handler);
            } catch (Exception e) {
                log.error("Error polling SQS queue {}: {}", queueName, e.getMessage());
            }
        }, 0, 1, TimeUnit.SECONDS);
        log.info("Started listener for SQS queue: {}", queueName);
    }

    @Override
    public long queueSize(String queueName) {
        String queueUrl = resolveQueueUrl(queueName);
        GetQueueAttributesResponse response = sqsClient.getQueueAttributes(
            GetQueueAttributesRequest.builder()
                .queueUrl(queueUrl)
                .attributeNames(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES)
                .build()
        );
        return Long.parseLong(
            response.attributes().getOrDefault(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES, "0")
        );
    }

    private String resolveQueueUrl(String queueName) {
        String url = queueUrlMap.get(queueName);
        if (url == null) {
            throw new IllegalArgumentException("No URL mapping found for queue: " + queueName);
        }
        return url;
    }
}
