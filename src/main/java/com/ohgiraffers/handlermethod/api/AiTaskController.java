package com.ohgiraffers.handlermethod.api;

import com.ohgiraffers.handlermethod.dto.AiTaskCreateRequest;
import com.ohgiraffers.handlermethod.dto.AiTaskResponse;
import com.ohgiraffers.handlermethod.service.AiTaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai-tasks")
public class AiTaskController {

    private final AiTaskService aiTaskService;

    public AiTaskController(AiTaskService aiTaskService) {
        this.aiTaskService = aiTaskService;
    }

    @PostMapping
    public AiTaskResponse createTask(@Valid @RequestBody AiTaskCreateRequest request) {
        return aiTaskService.createTask(request);
    }

    @GetMapping("/{taskId}")
    public AiTaskResponse findTask(@PathVariable String taskId) {
        return aiTaskService.findTask(taskId);
    }
}
