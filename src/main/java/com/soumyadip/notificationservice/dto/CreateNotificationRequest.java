package com.soumyadip.notificationservice.dto;

import com.soumyadip.notificationservice.enums.NotificationType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
//@NoArgsConstructor
//@AllArgsConstructor
public class CreateNotificationRequest {

    @NotNull
    private Long userId;

    @NotNull
    private NotificationType eventType;

    @NotBlank
    private String title;

    @NotBlank
    private String message;
}
