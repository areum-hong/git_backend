package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskRequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTaskRequestPayload(
        @NotBlank String taskId,
        @NotNull TaskRequestType requestType,
        @NotBlank String requestedBy,
        String note
) {
}
