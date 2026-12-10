package net.javaguides.springboot.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javaguides.springboot.dto.WikimediaEvent;
import net.javaguides.springboot.entity.WikimediaData;
import net.javaguides.springboot.repository.WikimediaDataRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SqsDatabaseConsumer {

    private final WikimediaDataRepository dataRepository;
    private final ObjectMapper objectMapper;

    /**
     * SQS delivers the raw message body, so it has to be deserialized manually.
     * A failing message is not acknowledged and stays in the queue for a later retry.
     */
    @SqsListener("${app.sqs.queue-name}")
    public void consume(String messageBody) {
        WikimediaEvent event = deserialize(messageBody);

        log.info("Event received: '{}'", event);

        WikimediaData wikimediaData = WikimediaData.builder()
                .schema(event.schema())
                .meta(event.meta())
                .type(event.type())
                .namespace(event.namespace())
                .title(event.title())
                .title_url(event.title_url())
                .comment(event.comment())
                .timestamp(event.timestamp())
                .user(event.user())
                .bot(event.bot())
                .notify_url(event.notify_url())
                .minor(event.minor())
                .patrolled(event.patrolled())
                .length(event.length())
                .revision(event.revision())
                .server_url(event.server_url())
                .server_name(event.server_name())
                .server_script_path(event.server_script_path())
                .wiki(event.wiki())
                .parsedcomment(event.parsedcomment())
                .build();

        dataRepository.save(wikimediaData);
    }

    private WikimediaEvent deserialize(String messageBody) {
        try {
            return objectMapper.readValue(messageBody, WikimediaEvent.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Malformed SQS message body: " + messageBody, e);
        }
    }
}
