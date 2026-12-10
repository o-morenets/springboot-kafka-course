package net.javaguides.springboot.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.QueueNameExistsException;

import java.util.concurrent.CompletionException;

/**
 * Creates the target queue on startup so the application does not depend on a pre-existing queue.
 * SQS has no equivalent of Kafka's auto-created topics - the queue must exist before it can be used.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SqsQueueInitializer {

    private final SqsAsyncClient sqsAsyncClient;

    @Value("${app.sqs.queue-name}")
    private String queueName;

    @EventListener(ApplicationReadyEvent.class)
    public void createQueueIfMissing() {
        try {
            String queueUrl = sqsAsyncClient.createQueue(CreateQueueRequest.builder().queueName(queueName).build())
                    .join()
                    .queueUrl();
            log.info("SQS queue '{}' is ready (url: {})", queueName, queueUrl);
        } catch (CompletionException e) {
            if (e.getCause() instanceof QueueNameExistsException) {
                log.info("SQS queue '{}' already exists", queueName);
                return;
            }
            log.error("Could not create SQS queue '{}': {}", queueName, e.getMessage());
            throw e;
        }
    }
}
