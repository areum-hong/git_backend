package com.gitconnect.app.dto;

import java.util.List;

public record TaskListResponse(
        List<TaskSummaryResponse> items,
        int page,
        int size,
        int totalElements,
        int totalPages
) {
}
