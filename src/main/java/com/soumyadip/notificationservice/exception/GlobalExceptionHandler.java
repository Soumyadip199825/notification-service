package com.soumyadip.notificationservice.exception;

import com.soumyadip.notificationservice.dto.ErrorResponse;
import com.soumyadip.notificationservice.dto.ValidationErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(
            NotificationNotFoundException.class
    )
    public ResponseEntity<ErrorResponse>
    handleNotificationNotFound(
            NotificationNotFoundException ex){

        log.warn(
                "Notification not found. id={}",
                ex.getNotificationId()
        );

        ErrorResponse response =
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.NOT_FOUND.value())
                        .error("NOT_FOUND")
                        .message(ex.getMessage())
                        .build();

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }
    @ExceptionHandler(
            MethodArgumentNotValidException.class
    )
    public ResponseEntity<ValidationErrorResponse>
    handleValidationException(
            MethodArgumentNotValidException ex){

        log.warn(
                "Validation failed"
        );

        Map<String,String> errors =
                new HashMap<>();

        for(FieldError error :
                ex.getBindingResult()
                        .getFieldErrors()){

            errors.put(
                    error.getField(),
                    error.getDefaultMessage()
            );
        }
        ValidationErrorResponse response =
                ValidationErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(
                                HttpStatus.BAD_REQUEST.value()
                        )
                        .errors(errors)
                        .build();
        return ResponseEntity
                .badRequest()
                .body(response);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse>
    handleGenericException(
            Exception ex){

        log.error(
                "Unexpected exception occurred",
                ex
        );

        ErrorResponse error = ErrorResponse
                .builder()
                .timestamp(LocalDateTime.now())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message(ex.getMessage())
                .build();
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
