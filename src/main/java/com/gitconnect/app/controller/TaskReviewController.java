package com.gitconnect.app.controller;

import com.gitconnect.app.dto.TaskApprovalPayload;
import com.gitconnect.app.dto.TaskApprovalResponse;
import com.gitconnect.app.dto.TaskHistoryResponse;
import com.gitconnect.app.dto.TaskRerunPayload;
import com.gitconnect.app.dto.TaskRerunResponse;
import com.gitconnect.app.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks/{taskId}")
public class TaskReviewController {

    private final TaskService taskService;

    public TaskReviewController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/history")
    public TaskHistoryResponse getHistory(@PathVariable String taskId) {
        return taskService.getTaskHistory(taskId);
    }

    @PostMapping("/approval")
    public TaskApprovalResponse reviewTask(@PathVariable String taskId, @Valid @RequestBody TaskApprovalPayload payload) {
        return taskService.reviewTask(taskId, payload);
    }

    @PostMapping("/rerun")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TaskRerunResponse rerunTask(@PathVariable String taskId, @Valid @RequestBody TaskRerunPayload payload) {
        return taskService.rerunTask(taskId, payload);
    }
}
