package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskStatus;
import com.gitconnect.app.domain.TaskRequestType;

public record CreateTaskRequestResponse(
        String requestId,
        String taskId,
        TaskRequestType requestType,
        TaskStatus status,
        String message,
        String requestedAt
) {
}
