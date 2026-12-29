package com.soumyadip.notificationservice.exception;

public class RetryableNotificationException extends RuntimeException {
    public RetryableNotificationException(String message) {
        super(message);
    }
}
