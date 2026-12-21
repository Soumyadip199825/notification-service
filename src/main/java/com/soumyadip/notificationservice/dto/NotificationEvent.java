package com.soumyadip.notificationservice.dto;

import com.soumyadip.notificationservice.enums.NotificationType;

public record NotificationEvent(
        String eventId,
        Long userId,
        NotificationType eventType,
        String title,
        String message
) {}