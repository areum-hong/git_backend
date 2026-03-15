package com.gitconnect.app.domain;

public record TaskHistoryItem(
        HistoryType type,
        String actor,
        String message,
        String occurredAt
) {
}
