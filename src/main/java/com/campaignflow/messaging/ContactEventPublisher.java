package com.campaignflow.messaging;

import com.campaignflow.domain.Contact;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Phát event ContactImported lên Kafka.
 *
 * Chưa dùng outbox pattern: nếu Kafka chết sau khi DB commit, event mất. Lỗi này có thật
 * và sẽ được sửa ở mùa 3 — trên hình, không phải trên slide.
 */
@Service
public class ContactEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ContactEventPublisher.class);
    static final String TOPIC = "contacts.v1";

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public ContactEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    public void publish(Contact contact) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("eventType", "ContactImported");
        event.put("contactId", contact.getId().toString());
        event.put("externalRef", contact.getExternalRef());
        event.put("programId", contact.getProgramId());
        event.put("status", contact.getStatus());
        event.put("occurredAt", contact.getCreatedAt().toString());

        try {
            String payload = mapper.writeValueAsString(event);
            // Key = externalRef: cùng một contact luôn vào cùng partition → giữ thứ tự.
            kafka.send(TOPIC, contact.getExternalRef(), payload)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("gửi event thất bại contactId={}", contact.getId(), error);
                        } else {
                            log.info("ContactImported contactId={} partition={} offset={}",
                                    contact.getId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("không serialize được event cho contact " + contact.getId(), e);
        }
    }
}
