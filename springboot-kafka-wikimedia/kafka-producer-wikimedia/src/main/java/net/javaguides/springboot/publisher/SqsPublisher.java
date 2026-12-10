package net.javaguides.springboot.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javaguides.springboot.dto.WikimediaEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SqsPublisher {

    private final SqsTemplate sqsTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.sqs.queue-name}")
    private String queueName;

    public void sendMessage(String message) {
        try {
            // Parse JSON string into WikimediaEvent object
            WikimediaEvent event = objectMapper.readValue(message, WikimediaEvent.class);

            // SQS messages are always plain strings, so the event has to be serialized to JSON
            String payload = objectMapper.writeValueAsString(event);

            log.info("Sending event '{}' from '{}' to SQS queue: '{}'", event.type(), event.server_name(), queueName);
            sqsTemplate.send(to -> to.queue(queueName).payload(payload));
        } catch (Exception e) {
            log.error("Error sending message to SQS queue '{}': {}", queueName, e.getMessage());
        }
    }
}
