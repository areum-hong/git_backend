package com.gitconnect.app.controller;

import com.gitconnect.app.dto.TaskDetailResponse;
import com.gitconnect.app.dto.TaskListResponse;
import com.gitconnect.app.dto.TaskStatusResponse;
import com.gitconnect.app.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public TaskListResponse getTasks(@RequestParam(required = false) String status,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size) {
        return taskService.getTasks(status, keyword, page, size);
    }

    @GetMapping("/{taskId}")
    public TaskDetailResponse getTask(@PathVariable String taskId) {
        return taskService.getTaskDetail(taskId);
    }

    @GetMapping("/{taskId}/status")
    public TaskStatusResponse getTaskStatus(@PathVariable String taskId) {
        return taskService.getTaskStatus(taskId);
    }
}
