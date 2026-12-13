package com.soumyadip.notificationservice.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Data
@Entity
@Builder
@Table(name = "user_notification_stats")
public class UserNotificationStats {

    @Id
    private Long userId;

    private Long unreadCount;
}