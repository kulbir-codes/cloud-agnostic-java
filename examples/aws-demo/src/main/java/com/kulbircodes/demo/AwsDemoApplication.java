package com.kulbircodes.demo;

import com.kulbircodes.cloudagnostic.core.StorageService;
import com.kulbircodes.cloudagnostic.core.MessagingService;
import com.kulbircodes.cloudagnostic.core.QueueService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "com.kulbircodes")
public class AwsDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AwsDemoApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(StorageService storage, MessagingService messaging, QueueService queue) {
        return args -> {
            // All three services are backed by AWS (S3, SNS, SQS)
            // without any AWS-specific code here

            storage.upload("my-bucket", "demo/hello.txt",
                "Hello from AWS!".getBytes(), "text/plain");

            messaging.publish("orders", "{\"orderId\": 42, \"status\": \"created\"}");

            queue.send("tasks", "{\"task\": \"process-order\", \"orderId\": 42}");

            System.out.println("AWS demo completed — check S3, SNS, and SQS.");
        };
    }
}
