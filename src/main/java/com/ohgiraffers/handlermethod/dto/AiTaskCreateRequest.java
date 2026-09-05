package com.ohgiraffers.handlermethod.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AiTaskCreateRequest(
        @NotBlank(message = "userId is required")
        String userId,

        @NotBlank(message = "taskType is required")
        String taskType,

        @NotBlank(message = "inputText is required")
        String inputText,

        @Min(value = 1, message = "priority must be greater than or equal to 1")
        @Max(value = 5, message = "priority must be less than or equal to 5")
        int priority
) {
}
