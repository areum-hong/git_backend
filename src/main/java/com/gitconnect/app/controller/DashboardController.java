package com.gitconnect.app.controller;

import com.gitconnect.app.dto.DashboardSummaryResponse;
import com.gitconnect.app.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final TaskService taskService;

    public DashboardController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary() {
        return taskService.getDashboardSummary();
    }
}
