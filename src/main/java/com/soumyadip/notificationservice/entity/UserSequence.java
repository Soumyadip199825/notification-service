package com.soumyadip.notificationservice.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@Entity
@Table(name = "user_sequence")
public class UserSequence {
    @Id
    private Long userId;

    private Long nextSequence;
}
