# Spring Boot + Apache Kafka — The Quickstart Practical Guide — Udemy course

## Modules:
### [kafka-producer-wikimedia](springboot-kafka-wikimedia/kafka-producer-wikimedia)
### [kafka-consumer-wikimedia-db](springboot-kafka-wikimedia/kafka-consumer-wikimedia-db)

Course link: https://www.udemy.com/course/spring-boot-and-apache-kafka/?referralCode=545DF9E4BA28DAAA2832

## Running the Wikimedia modules with Amazon SQS (LocalStack)

The `springboot-kafka-wikimedia` modules talk to **Amazon SQS** through
[Spring Cloud AWS](https://awspring.io/) instead of Kafka. They can be run against a local
SQS simulator such as [LocalStack](https://localstack.cloud/).

### 1. Start the dependencies

```bash
docker compose up -d mysql      # MySQL on port 3308
localstack start -d             # LocalStack edge on port 4566
```

### 2. Start the applications

```bash
# Producer (port 8081) - creates the SQS queue if it does not exist yet
mvn -pl springboot-kafka-wikimedia/kafka-producer-wikimedia spring-boot:run

# Consumer (port 8082) - stores the received events in MySQL
mvn -pl springboot-kafka-wikimedia/kafka-consumer-wikimedia-db spring-boot:run
```

### 3. Start publishing

```bash
curl -X POST http://localhost:8081/api/v1/wikimedia/start
```

Events are consumed from the Wikimedia SSE stream, published to the `my-q` SQS queue and
written to the `wikimedia_recentchange` table.

### Configuration

| Property | Default | Description |
|---|---|---|
| `spring.cloud.aws.endpoint` | `http://localhost:4566` | LocalStack edge endpoint |
| `spring.cloud.aws.region.static` | `us-east-1` | Region used by the AWS SDK |
| `spring.cloud.aws.credentials.access-key` / `.secret-key` | `test` | Any value works for LocalStack |
| `app.sqs.queue-name` | `my-q` | Target SQS queue |

All of them can be overridden on the command line, e.g.
`--app.sqs.queue-name=my-other-queue`.

# Blog posts on JavaGuides

## Module:

### [springboot-kafka-tutorial](springboot-kafka-tutorial) - [README.md](springboot-kafka-tutorial/README.md)

### Spring Boot Kafka Producer Consumer Example Tutorial
- https://www.javaguides.net/2022/05/spring-boot-kafka-producer-consumer-example-tutorial.html

### Spring Boot Kafka JsonSerializer and JsonDeserializer Example
- https://www.javaguides.net/2022/05/spring-boot-kafka-jsonserializer-and-Jsondeserializer-example.html
