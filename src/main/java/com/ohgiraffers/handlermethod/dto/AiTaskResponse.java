package com.ohgiraffers.handlermethod.dto;

public record AiTaskResponse(
        String taskId,
        String status,
        String message,
        String thread
) {
}
