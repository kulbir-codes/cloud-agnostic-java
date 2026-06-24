package com.kulbircodes.demo;

import com.kulbircodes.cloudagnostic.core.StorageService;
import com.kulbircodes.cloudagnostic.core.MessagingService;
import com.kulbircodes.cloudagnostic.core.QueueService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "com.kulbircodes")
public class AzureDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AzureDemoApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(StorageService storage, MessagingService messaging, QueueService queue) {
        return args -> {
            // Exact same business logic — now backed by Azure Blob, Service Bus
            // The ONLY change was cloud.provider=azure in application.yml

            storage.upload("my-container", "demo/hello.txt",
                "Hello from Azure!".getBytes(), "text/plain");

            messaging.publish("orders", "{\"orderId\": 42, \"status\": \"created\"}");

            queue.send("tasks", "{\"task\": \"process-order\", \"orderId\": 42}");

            System.out.println("Azure demo completed — check Blob Storage and Service Bus.");
        };
    }
}
