<div align="center">

# ☁️ Cloud-Agnostic Java

### Swap AWS, Azure, or On-Prem with a Single Config Change

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![AWS](https://img.shields.io/badge/AWS-S3%20|%20SQS%20|%20SNS-FF9900?style=for-the-badge&logo=amazonaws&logoColor=white)](https://aws.amazon.com/)
[![Azure](https://img.shields.io/badge/Azure-Blob%20|%20Service%20Bus-0078D4?style=for-the-badge&logo=microsoftazure&logoColor=white)](https://azure.microsoft.com/)
[![Kafka](https://img.shields.io/badge/Kafka-On--Prem-231F20?style=for-the-badge&logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](LICENSE)

<br/>

> **Reference implementation of a cloud-abstraction pattern used in production at an enterprise CMS company — enables switching between AWS, Azure, and on-prem infrastructure without touching business logic.**

</div>

---

## 🎯 Problem

Most enterprise applications hard-code cloud provider SDKs throughout their business logic:

```java
// ❌ Tightly coupled — AWS SDK calls scattered everywhere
s3Client.putObject(PutObjectRequest.builder().bucket("my-bucket").key("doc.pdf").build(), ...);
sqsClient.sendMessage(SendMessageRequest.builder().queueUrl(url).messageBody(msg).build());
snsClient.publish(PublishRequest.builder().topicArn(arn).message(msg).build());
```

When the business needs to migrate to Azure, support hybrid deployments, or run locally for development — **you're rewriting every service**.

## ✅ Solution

A clean abstraction layer using **Strategy + Factory patterns** that lets you swap the entire cloud backend with one property:

```yaml
cloud:
  provider: aws    # Change to 'azure' or 'local' — that's it.
```

```java
// ✅ Business logic is provider-agnostic
@Service
public class OrderService {
    private final StorageService storage;       // Could be S3, Blob, or filesystem
    private final MessagingService messaging;   // Could be SNS, Service Bus, or Kafka
    private final QueueService queue;           // Could be SQS, Service Bus, or ActiveMQ

    public void processOrder(Order order) {
        storage.upload("orders", order.getId() + ".json", serialize(order), "application/json");
        messaging.publish("order-events", toEvent(order));
        queue.send("fulfillment", toTask(order));
    }
}
```

---

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                     Business Logic Layer                       │
│                                                                │
│   OrderService    AnalyticsService    NotificationService      │
│        │                │                     │                │
│        ▼                ▼                     ▼                │
│  ┌──────────┐    ┌──────────────┐     ┌─────────────┐        │
│  │ Storage  │    │  Messaging   │     │    Queue    │        │
│  │ Service  │    │   Service    │     │   Service   │        │
│  │(interface)│   │ (interface)  │     │ (interface) │        │
│  └────┬─────┘    └──────┬───────┘     └──────┬──────┘        │
├───────┼─────────────────┼────────────────────┼───────────────┤
│       │     CloudServiceFactory (Strategy + Factory)          │
│       │         cloud.provider = ?                            │
│  ┌────┼─────────────────┼────────────────────┼──────────┐    │
│  │    ▼                 ▼                    ▼          │    │
│  │  ┌─────┐  ┌─────┐  ┌──────┐  ┌─────┐  ┌────┐      │    │
│  │  │ S3  │  │Blob │  │ SNS  │  │ Bus │  │SQS │ ...  │    │
│  │  └─────┘  └─────┘  └──────┘  └─────┘  └────┘      │    │
│  │   AWS       Azure    AWS      Azure     AWS         │    │
│  │                                                      │    │
│  │  ┌──────┐  ┌────────┐  ┌────────┐                  │    │
│  │  │Local │  │ Kafka  │  │ActiveMQ│                   │    │
│  │  │ FS   │  │        │  │        │                   │    │
│  │  └──────┘  └────────┘  └────────┘                   │    │
│  │   On-Prem / Local Development                        │    │
│  └──────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────┘
```

### Design Patterns Used

| Pattern | Where | Why |
|---------|-------|-----|
| **Strategy** | `StorageService`, `MessagingService`, `QueueService` interfaces | Define a family of interchangeable algorithms (provider implementations) |
| **Factory** | `CloudServiceFactory` | Create the correct strategy based on configuration |
| **Auto-Configuration** | `CloudProviderAutoConfiguration` | Spring Boot convention — zero boilerplate in consuming apps |
| **Dependency Inversion** | All business services depend on interfaces, not implementations | SOLID principle — high-level modules don't depend on low-level details |

---

## 📋 Supported Services

| Service | AWS | Azure | Local / On-Prem |
|---------|-----|-------|-----------------|
| **Storage** | S3 | Blob Storage | Local filesystem |
| **Messaging** (Pub/Sub) | SNS | Service Bus Topics | Kafka |
| **Queuing** (Point-to-Point) | SQS | Service Bus Queues | ActiveMQ |

---

## 🚀 Quick Start

### 1. Clone & Build

```bash
git clone https://github.com/kulbir-codes/cloud-agnostic-java.git
cd cloud-agnostic-java
mvn clean install
```

### 2. Choose Your Provider

Edit `src/main/resources/application.yml`:

<details>
<summary><b>AWS Configuration</b></summary>

```yaml
cloud:
  provider: aws
  aws:
    region: us-east-1
    topic-arns:
      orders: "arn:aws:sns:us-east-1:123456789:orders-topic"
    queue-urls:
      tasks: "https://sqs.us-east-1.amazonaws.com/123456789/tasks-queue"
```
</details>

<details>
<summary><b>Azure Configuration</b></summary>

```yaml
cloud:
  provider: azure
  azure:
    storage-connection-string: "${AZURE_STORAGE_CONNECTION_STRING}"
    service-bus-connection-string: "${AZURE_SERVICEBUS_CONNECTION_STRING}"
```
</details>

<details>
<summary><b>Local / On-Prem Configuration</b></summary>

```yaml
cloud:
  provider: local
  local:
    storage-root-dir: "./data/storage"

spring:
  kafka:
    bootstrap-servers: localhost:9092
  activemq:
    broker-url: tcp://localhost:61616
```
</details>

### 3. Run an Example

```bash
# Run the on-prem demo (no cloud credentials needed)
cd examples/onprem-demo
mvn spring-boot:run
```

---

## 📁 Project Structure

```
cloud-agnostic-java/
├── src/main/java/com/kulbircodes/cloudagnostic/
│   ├── core/                          # Provider-agnostic interfaces
│   │   ├── StorageService.java        #   upload, download, delete, list, presign
│   │   ├── MessagingService.java      #   publish, subscribe (pub/sub)
│   │   ├── QueueService.java          #   send, receive, acknowledge (point-to-point)
│   │   └── CloudProvider.java         #   AWS | AZURE | LOCAL enum
│   ├── providers/
│   │   ├── aws/                       # AWS implementations
│   │   │   ├── S3StorageService.java
│   │   │   ├── SnsMessagingService.java
│   │   │   └── SqsQueueService.java
│   │   ├── azure/                     # Azure implementations
│   │   │   ├── BlobStorageService.java
│   │   │   ├── ServiceBusMessagingService.java
│   │   │   └── ServiceBusQueueService.java
│   │   └── local/                     # On-prem implementations
│   │       ├── LocalFileStorageService.java
│   │       ├── KafkaMessagingService.java
│   │       └── ActiveMqQueueService.java
│   ├── factory/
│   │   └── CloudServiceFactory.java   # Creates correct impl based on config
│   └── autoconfigure/
│       ├── CloudProviderAutoConfiguration.java
│       └── CloudProperties.java       # Type-safe config binding
├── examples/
│   ├── aws-demo/                      # Same business logic, AWS backend
│   ├── azure-demo/                    # Same business logic, Azure backend
│   └── onprem-demo/                   # Same business logic, local backend
├── pom.xml
└── README.md
```

---

## 🔧 Adding a New Provider

The architecture is open for extension. To add GCP support:

**1. Implement the interfaces:**

```java
public class GcsStorageService implements StorageService {
    private final Storage gcsClient;

    @Override
    public void upload(String container, String key, byte[] data, String contentType) {
        BlobId blobId = BlobId.of(container, key);
        gcsClient.create(BlobInfo.newBuilder(blobId).setContentType(contentType).build(), data);
    }
    // ... implement remaining methods
}
```

**2. Add to the factory:**

```java
case GCP -> {
    Storage gcsClient = StorageOptions.getDefaultInstance().getService();
    yield new GcsStorageService(gcsClient);
}
```

**3. Add config:**

```yaml
cloud:
  provider: gcp
  gcp:
    project-id: my-project
```

That's it. Zero changes to business logic.

---

## 🧱 SOLID Principles in Action

| Principle | How It's Applied |
|-----------|-----------------|
| **S** — Single Responsibility | Each provider class handles one service for one cloud |
| **O** — Open/Closed | Add new providers without modifying existing code |
| **L** — Liskov Substitution | Any `StorageService` impl is interchangeable at runtime |
| **I** — Interface Segregation | Separate interfaces for storage, messaging, and queuing |
| **D** — Dependency Inversion | Business logic depends on abstractions, not AWS/Azure SDKs |

---

## 🔭 Production Considerations

This reference implementation demonstrates the core pattern. The production system additionally included:

- **Health checks** per provider (S3 bucket reachability, Service Bus connection validation)
- **Circuit breakers** via Resilience4j for provider failover
- **Metrics** — Micrometer gauges per provider operation (latency, error rate)
- **Multi-provider** — use AWS for storage + Kafka for messaging simultaneously
- **Provider migration tooling** — bulk-copy data between providers during transitions

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

---

<div align="center">

**Built with a focus on clean architecture and cloud portability**

*Reference implementation of a pattern used in production at an enterprise CMS company for cross-cloud deployments.*

</div>
