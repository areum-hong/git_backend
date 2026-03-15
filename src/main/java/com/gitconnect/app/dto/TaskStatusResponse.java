package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskStatus;
import com.gitconnect.app.domain.TaskTimelineItem;

import java.util.List;

public record TaskStatusResponse(
        String taskId,
        TaskStatus currentStatus,
        String lastMessage,
        List<TaskTimelineItem> timeline,
        String updatedAt
) {
}
