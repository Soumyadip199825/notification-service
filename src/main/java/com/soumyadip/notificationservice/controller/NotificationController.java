package com.soumyadip.notificationservice.controller;



import com.soumyadip.notificationservice.dto.CreateNotificationRequest;
import com.soumyadip.notificationservice.dto.NotificationResponse;
import com.soumyadip.notificationservice.dto.UnreadCountResponse;
import com.soumyadip.notificationservice.enums.NotificationStatus;
import com.soumyadip.notificationservice.service.NotificationService;
import com.soumyadip.notificationservice.service.RedisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final RedisService redisService;

    @GetMapping("/redis-test")
    public String redisTest() {

        redisService.saveValue(
                "test",
                "hello"
        );

        return (String)
                redisService.getValue(
                        "test"
                );
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(
            @Valid
            @RequestBody CreateNotificationRequest request) {

        NotificationResponse response =
                notificationService.createNotification(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

//  without status: GET /users/1?page=0&size=10
//  with status: GET /users/1?status=UNREAD&page=0&size=10
    @GetMapping("/users/{userId}")
    public ResponseEntity<Page<NotificationResponse>>
    getNotifications(
            @PathVariable Long userId,
            @RequestParam(required = false)
            NotificationStatus status,
            Pageable pageable) {

        return ResponseEntity.ok(
                notificationService
                        .getNotifications(
                                userId,
                                status,
                                pageable
                        )
        );
    }

    @GetMapping("/users/{userId}/unread-count")
    public ResponseEntity<UnreadCountResponse> getUnreadCount(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                notificationService.getUnreadCount(
                        userId
                )
        );
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long notificationId) {

        notificationService.markAsRead(
                notificationId
        );

        return ResponseEntity
                .noContent()
                .build();
    }

    @PatchMapping("/users/{userId}/read-all")
    public ResponseEntity<Void> markAllAsRead(
            @PathVariable Long userId) {

        notificationService.markAllAsRead(
                userId
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}
