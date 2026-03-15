package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskHistoryItem;

import java.util.List;

public record TaskHistoryResponse(
        String taskId,
        List<TaskHistoryItem> items
) {
}
