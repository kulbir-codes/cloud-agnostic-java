package com.kulbircodes.cloudagnostic.factory;

import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.kulbircodes.cloudagnostic.autoconfigure.CloudProperties;
import com.kulbircodes.cloudagnostic.core.*;
import com.kulbircodes.cloudagnostic.providers.aws.*;
import com.kulbircodes.cloudagnostic.providers.azure.*;
import com.kulbircodes.cloudagnostic.providers.local.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * Factory that creates the correct service implementations based on the configured cloud provider.
 * Change cloud.provider in application.yml to switch all services at once.
 */
public class CloudServiceFactory {

    private static final Logger log = LoggerFactory.getLogger(CloudServiceFactory.class);
    private final CloudProperties properties;
    private final CloudProvider provider;

    public CloudServiceFactory(CloudProperties properties) {
        this.properties = properties;
        this.provider = CloudProvider.fromString(properties.getProvider());
        log.info("CloudServiceFactory initialized with provider: {}", provider);
    }

    public StorageService createStorageService() {
        return switch (provider) {
            case AWS -> {
                Region region = Region.of(properties.getAws().getRegion());
                S3Client s3Client = S3Client.builder().region(region).build();
                S3Presigner presigner = S3Presigner.builder().region(region).build();
                yield new S3StorageService(s3Client, presigner);
            }
            case AZURE -> {
                BlobServiceClient blobClient = new BlobServiceClientBuilder()
                    .connectionString(properties.getAzure().getStorageConnectionString())
                    .buildClient();
                yield new BlobStorageService(blobClient);
            }
            case LOCAL -> new LocalFileStorageService(properties.getLocal().getStorageRootDir());
        };
    }

    public MessagingService createMessagingService() {
        return switch (provider) {
            case AWS -> {
                Region region = Region.of(properties.getAws().getRegion());
                SnsClient snsClient = SnsClient.builder().region(region).build();
                yield new SnsMessagingService(snsClient, properties.getAws().getTopicArns());
            }
            case AZURE -> new ServiceBusMessagingService(
                properties.getAzure().getServiceBusConnectionString()
            );
            case LOCAL -> {
                log.info("Kafka messaging requires Spring Kafka auto-configuration; inject KafkaTemplate manually");
                yield null;
            }
        };
    }

    public QueueService createQueueService() {
        return switch (provider) {
            case AWS -> {
                Region region = Region.of(properties.getAws().getRegion());
                SqsClient sqsClient = SqsClient.builder().region(region).build();
                yield new SqsQueueService(sqsClient, properties.getAws().getQueueUrls());
            }
            case AZURE -> new ServiceBusQueueService(
                properties.getAzure().getServiceBusConnectionString()
            );
            case LOCAL -> {
                log.info("ActiveMQ queue requires Spring JMS auto-configuration; inject JmsTemplate manually");
                yield null;
            }
        };
    }

    public CloudProvider getProvider() {
        return provider;
    }
}
