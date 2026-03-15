package com.gitconnect.app.dto;

import com.gitconnect.app.domain.TaskStatus;
import com.gitconnect.app.domain.PrStatus;
import com.gitconnect.app.domain.ReviewStatus;

public record TaskSummaryResponse(
        String taskId,
        String title,
        String summary,
        TaskStatus status,
        ReviewStatus reviewStatus,
        PrStatus prStatus,
        boolean backendNeeded,
        boolean frontendNeeded,
        int rerunCount,
        String updatedAt
) {
}
