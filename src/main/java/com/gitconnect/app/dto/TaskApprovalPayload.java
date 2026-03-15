package com.gitconnect.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TaskApprovalPayload(
        @NotNull Decision decision,
        @NotBlank String reviewer,
        String comment
) {
    public enum Decision {
        APPROVE,
        REJECT
    }
}
