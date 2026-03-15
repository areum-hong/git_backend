package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskStatus;

public record TaskWebhookUpdateResponse(
        String taskId,
        boolean accepted,
        TaskStatus status,
        String updatedAt
) {
}
