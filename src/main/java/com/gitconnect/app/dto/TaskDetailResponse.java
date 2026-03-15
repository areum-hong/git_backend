package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskAnalysis;
import com.gitconnect.app.domain.TaskLinks;
import com.gitconnect.app.domain.PrStatus;
import com.gitconnect.app.domain.ReviewStatus;
import com.gitconnect.app.domain.TaskStatus;

public record TaskDetailResponse(
        TaskInfo task,
        TaskAnalysis analysis,
        TaskLinks links,
        StatusInfo status,
        ReviewInfo review,
        PrInfo pr
) {
    public record TaskInfo(
            String taskId,
            String title,
            String summary,
            String description,
            TaskStatus status,
            String source,
            String requestedBy,
            String requestedAt,
            String updatedAt
    ) {
    }

    public record StatusInfo(
            TaskStatus current,
            String lastMessage
    ) {
    }

    public record ReviewInfo(
            ReviewStatus reviewStatus,
            String reviewedBy,
            String reviewedAt,
            String reviewComment
    ) {
    }

    public record PrInfo(
            PrStatus prStatus,
            String prUrl,
            int rerunCount
    ) {
    }
}
