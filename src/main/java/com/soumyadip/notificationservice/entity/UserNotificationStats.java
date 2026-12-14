package com.soumyadip.notificationservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_notification_stats")
public class UserNotificationStats {

    @Id
    private Long userId;

    private Long unreadCount;
}