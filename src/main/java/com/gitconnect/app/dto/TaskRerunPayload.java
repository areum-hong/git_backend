package com.gitconnect.app.dto;

import jakarta.validation.constraints.NotBlank;

public record TaskRerunPayload(
        @NotBlank String requestedBy,
        String reason
) {
}
