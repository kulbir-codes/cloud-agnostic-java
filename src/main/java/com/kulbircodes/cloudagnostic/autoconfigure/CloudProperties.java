package com.kulbircodes.cloudagnostic.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "cloud")
public class CloudProperties {

    private String provider = "local";

    private AwsProperties aws = new AwsProperties();
    private AzureProperties azure = new AzureProperties();
    private LocalProperties local = new LocalProperties();

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public AwsProperties getAws() { return aws; }
    public void setAws(AwsProperties aws) { this.aws = aws; }
    public AzureProperties getAzure() { return azure; }
    public void setAzure(AzureProperties azure) { this.azure = azure; }
    public LocalProperties getLocal() { return local; }
    public void setLocal(LocalProperties local) { this.local = local; }

    public static class AwsProperties {
        private String region = "us-east-1";
        private Map<String, String> topicArns = Map.of();
        private Map<String, String> queueUrls = Map.of();

        public String getRegion() { return region; }
        public void setRegion(String region) { this.region = region; }
        public Map<String, String> getTopicArns() { return topicArns; }
        public void setTopicArns(Map<String, String> topicArns) { this.topicArns = topicArns; }
        public Map<String, String> getQueueUrls() { return queueUrls; }
        public void setQueueUrls(Map<String, String> queueUrls) { this.queueUrls = queueUrls; }
    }

    public static class AzureProperties {
        private String storageConnectionString;
        private String serviceBusConnectionString;

        public String getStorageConnectionString() { return storageConnectionString; }
        public void setStorageConnectionString(String s) { this.storageConnectionString = s; }
        public String getServiceBusConnectionString() { return serviceBusConnectionString; }
        public void setServiceBusConnectionString(String s) { this.serviceBusConnectionString = s; }
    }

    public static class LocalProperties {
        private String storageRootDir = "./data/storage";

        public String getStorageRootDir() { return storageRootDir; }
        public void setStorageRootDir(String storageRootDir) { this.storageRootDir = storageRootDir; }
    }
}
