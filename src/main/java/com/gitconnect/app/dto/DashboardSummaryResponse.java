package com.gitconnect.app.dto;

import java.util.List;
import java.util.Map;

public record DashboardSummaryResponse(
        int totalTasks,
        Map<String, Integer> statusCounts,
        int pendingApprovalCount,
        int openPrCount,
        int failedTaskCount,
        List<TaskSummaryResponse> recentTasks,
        String updatedAt
) {
}
