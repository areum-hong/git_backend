package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskStatus;

public record TaskRerunResponse(
        String taskId,
        TaskStatus status,
        int rerunCount,
        String requestedAt,
        String message
) {
}
