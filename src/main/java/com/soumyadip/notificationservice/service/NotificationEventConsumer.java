package com.soumyadip.notificationservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.soumyadip.notificationservice.dto.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationEventConsumer {

    private final ObjectMapper objectMapper;

    public NotificationEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "notification-events",
            groupId = "notification-group"
    )
    public void consume(String json) throws Exception {

        NotificationEvent event =
                objectMapper.readValue(
                        json,
                        NotificationEvent.class
                );

        log.info(
                "Received eventId={}, userId={}, type={}",
                event.eventId(),
                event.userId(),
                event.eventType()
        );
    }
}