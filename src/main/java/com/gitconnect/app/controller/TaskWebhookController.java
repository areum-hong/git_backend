package com.gitconnect.app.controller;

import com.gitconnect.app.dto.TaskWebhookUpdatePayload;
import com.gitconnect.app.dto.TaskWebhookUpdateResponse;
import com.gitconnect.app.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/tasks")
public class TaskWebhookController {

    private final TaskService taskService;

    public TaskWebhookController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TaskWebhookUpdateResponse updateTask(@Valid @RequestBody TaskWebhookUpdatePayload payload) {
        return taskService.applyWebhook(payload);
    }
}
