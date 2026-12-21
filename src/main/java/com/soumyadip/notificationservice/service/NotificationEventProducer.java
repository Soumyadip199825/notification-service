package com.soumyadip.notificationservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publish(String userId, String event) {

        kafkaTemplate.send(
                "notification-events",
                userId,
                event
        );
    }
}
