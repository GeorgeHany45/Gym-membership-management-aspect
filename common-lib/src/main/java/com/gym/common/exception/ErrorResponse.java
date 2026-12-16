package com.gym.common.exception;

import java.time.LocalDateTime;

/** The JSON error body returned by every service. */
public record ErrorResponse(String timestamp, int status, String error, String message, String path) {

    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(LocalDateTime.now().toString(), status, error, message, path);
    }
}