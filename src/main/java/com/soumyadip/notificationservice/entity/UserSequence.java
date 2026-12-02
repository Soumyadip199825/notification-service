package com.soumyadip.notificationservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@Entity
@Table(name = "user_sequence")
@NoArgsConstructor
@AllArgsConstructor
public class UserSequence {
    @Id
    private Long userId;

    private Long nextSequence;
}
