package com.kulbircodes.demo;

import com.kulbircodes.cloudagnostic.core.StorageService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "com.kulbircodes")
public class OnPremDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnPremDemoApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(StorageService storage) {
        return args -> {
            // Same interface — now backed by local filesystem, Kafka, ActiveMQ
            // Zero cloud dependencies needed

            storage.upload("my-bucket", "demo/hello.txt",
                "Hello from on-prem!".getBytes(), "text/plain");

            byte[] content = storage.download("my-bucket", "demo/hello.txt");
            System.out.println("Read back: " + new String(content));

            System.out.println("On-prem demo completed — check ./data/storage/");
        };
    }
}
