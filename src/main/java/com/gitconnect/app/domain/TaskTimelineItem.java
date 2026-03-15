package com.gitconnect.app.domain;

public record TaskTimelineItem(
        TaskStatus status,
        String message,
        String occurredAt,
        String source
) {
}
