package com.gitconnect.app.controller;

import com.gitconnect.app.dto.CreateTaskRequestPayload;
import com.gitconnect.app.dto.CreateTaskRequestResponse;
import com.gitconnect.app.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/task-requests")
public class TaskRequestController {

    private final TaskService taskService;

    public TaskRequestController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CreateTaskRequestResponse createRequest(@Valid @RequestBody CreateTaskRequestPayload payload) {
        return taskService.createTaskRequest(payload);
    }
}
