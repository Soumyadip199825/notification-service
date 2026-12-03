package com.soumyadip.notificationservice.exception;

public class NotificationNotFoundException
        extends RuntimeException {

    private final Long notificationId;

    public NotificationNotFoundException(
            Long notificationId) {

        super(
                "Notification not found with id: "
                        + notificationId
        );

        this.notificationId = notificationId;
    }

    public Long getNotificationId() {
        return notificationId;
    }
}
