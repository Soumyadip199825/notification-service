package com.soumyadip.notificationservice.controller;



import com.soumyadip.notificationservice.dto.CreateNotificationRequest;
import com.soumyadip.notificationservice.dto.NotificationResponse;
import com.soumyadip.notificationservice.dto.UnreadCountResponse;
import com.soumyadip.notificationservice.enums.NotificationStatus;
import com.soumyadip.notificationservice.service.NotificationService;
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

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(
            @RequestBody CreateNotificationRequest request) {

        NotificationResponse response =
                notificationService.createNotification(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

//    @GetMapping("/users/{userId}")
//    public ResponseEntity<Page<NotificationResponse>> getNotifications(
//            @PathVariable Long userId,
//            Pageable pageable) {
//
//        return ResponseEntity.ok(
//                notificationService.getNotifications(
//                        userId,
//                        pageable
//                )
//        );
//    }

//    @GetMapping("/users/{userId}/status")
//    public ResponseEntity<Page<NotificationResponse>>
//    getNotificationsByStatus(
//            @PathVariable Long userId,
//            @RequestParam NotificationStatus status,
//            Pageable pageable) {
//
//        return ResponseEntity.ok(
//                notificationService.getNotificationsByStatus(
//                        userId,
//                        status,
//                        pageable
//                )
//        );
//    }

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
