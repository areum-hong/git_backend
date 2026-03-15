package com.gitconnect.app.dto;

public record ApiErrorResponse(
        String code,
        String message,
        String timestamp,
        String path
) {
}
