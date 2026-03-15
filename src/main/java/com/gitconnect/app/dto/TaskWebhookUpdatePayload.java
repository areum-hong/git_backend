package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TaskWebhookUpdatePayload(
        @NotBlank String taskId,
        String title,
        String summary,
        @NotNull TaskStatus status,
        Boolean backendNeeded,
        Boolean frontendNeeded,
        String branchName,
        String docsPath,
        String sourceUrl,
        String message,
        @NotBlank String occurredAt,
        @NotBlank String source
) {
}
