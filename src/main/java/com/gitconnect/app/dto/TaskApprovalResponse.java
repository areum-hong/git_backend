package com.gitconnect.app.dto;

import com.gitconnect.app.domain.ReviewStatus;

public record TaskApprovalResponse(
        String taskId,
        ReviewStatus reviewStatus,
        String reviewedBy,
        String reviewedAt,
        String message
) {
}
