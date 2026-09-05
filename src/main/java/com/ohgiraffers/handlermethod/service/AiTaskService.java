package com.ohgiraffers.handlermethod.service;

import com.ohgiraffers.handlermethod.dto.AiTaskCreateRequest;
import com.ohgiraffers.handlermethod.dto.AiTaskResponse;
import com.ohgiraffers.handlermethod.exception.BusinessException;
import com.ohgiraffers.handlermethod.exception.ErrorCode;
import org.springframework.stereotype.Service;

@Service
public class AiTaskService {

    public AiTaskResponse createTask(AiTaskCreateRequest request) {
        if ("BLOCKED".equalsIgnoreCase(request.taskType())) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_RULE_VIOLATION,
                    "BLOCKED task type cannot be accepted"
            );
        }

        if ("FAIL_AI".equalsIgnoreCase(request.taskType())) {
            throw new BusinessException(
                    ErrorCode.EXTERNAL_AI_API_FAILED,
                    "External AI API request failed"
            );
        }

        return new AiTaskResponse(
                "task-001",
                "ACCEPTED",
                request.userId() + "님의 " + request.taskType() + " 작업 요청을 접수했습니다.",
                Thread.currentThread().toString()
        );
    }

    public AiTaskResponse findTask(String taskId) {
        if (!"task-001".equals(taskId)) {
            throw new BusinessException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "AI task was not found. taskId = " + taskId
            );
        }

        return new AiTaskResponse(
                "task-001",
                "COMPLETED",
                "AI task processing completed",
                Thread.currentThread().toString()
        );
    }
}
