package com.kulbircodes.cloudagnostic.providers.local;

import com.kulbircodes.cloudagnostic.core.QueueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.listener.DefaultMessageListenerContainer;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.TextMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class ActiveMqQueueService implements QueueService {

    private static final Logger log = LoggerFactory.getLogger(ActiveMqQueueService.class);
    private final JmsTemplate jmsTemplate;
    private final ConnectionFactory connectionFactory;
    private final Map<String, DefaultMessageListenerContainer> listeners = new ConcurrentHashMap<>();

    public ActiveMqQueueService(JmsTemplate jmsTemplate, ConnectionFactory connectionFactory) {
        this.jmsTemplate = jmsTemplate;
        this.connectionFactory = connectionFactory;
        log.info("Initialized ActiveMQ queue provider");
    }

    @Override
    public void send(String queueName, String message) {
        jmsTemplate.convertAndSend(queueName, message);
        log.debug("Sent message to ActiveMQ queue: {}", queueName);
    }

    @Override
    public void send(String queueName, String message, Map<String, String> attributes) {
        jmsTemplate.convertAndSend(queueName, message, msg -> {
            attributes.forEach((k, v) -> {
                try {
                    msg.setStringProperty(k, v);
                } catch (Exception e) {
                    log.warn("Failed to set message property: {}", k);
                }
            });
            return msg;
        });
    }

    @Override
    public List<String> receive(String queueName, int maxMessages, int waitTimeSeconds) {
        jmsTemplate.setReceiveTimeout(waitTimeSeconds * 1000L);
        List<String> messages = new ArrayList<>();
        for (int i = 0; i < maxMessages; i++) {
            jakarta.jms.Message msg = jmsTemplate.receive(queueName);
            if (msg == null) break;
            try {
                if (msg instanceof TextMessage textMessage) {
                    messages.add(textMessage.getText());
                }
            } catch (Exception e) {
                log.error("Error reading message from {}: {}", queueName, e.getMessage());
            }
        }
        return messages;
    }

    @Override
    public void acknowledge(String queueName, String receiptHandle) {
        log.debug("ActiveMQ uses session-based acknowledgment; explicit ack is a no-op");
    }

    @Override
    public void listen(String queueName, Consumer<String> handler) {
        DefaultMessageListenerContainer container = new DefaultMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setDestinationName(queueName);
        container.setMessageListener((jakarta.jms.MessageListener) message -> {
            try {
                if (message instanceof TextMessage textMessage) {
                    handler.accept(textMessage.getText());
                }
            } catch (Exception e) {
                log.error("Error processing message from {}: {}", queueName, e.getMessage());
            }
        });
        container.afterPropertiesSet();
        container.start();
        listeners.put(queueName, container);
        log.info("Started listener for ActiveMQ queue: {}", queueName);
    }

    @Override
    public long queueSize(String queueName) {
        log.warn("Queue size not directly available via JMS; use ActiveMQ admin API");
        return -1;
    }
}
