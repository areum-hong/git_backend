package com.gitconnect.app.domain;

import java.util.List;

public record TaskAnalysis(
        boolean backendNeeded,
        boolean frontendNeeded,
        List<String> backendTasks,
        List<String> frontendTasks,
        List<String> riskPoints
) {
}
