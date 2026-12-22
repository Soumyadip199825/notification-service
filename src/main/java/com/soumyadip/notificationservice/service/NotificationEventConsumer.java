package com.soumyadip.notificationservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.soumyadip.notificationservice.dto.NotificationEvent;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Slf4j
@Component
@AllArgsConstructor
public class NotificationEventConsumer {

    private final NotificationService notificationService;

    private final ObjectMapper objectMapper;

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
        notificationService.processNotificationEvent(event);

        log.info(
                "Received eventId={}, userId={}, type={}",
                event.eventId(),
                event.userId(),
                event.eventType()
        );
    }
}