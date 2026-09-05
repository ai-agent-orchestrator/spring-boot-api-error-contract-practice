package com.ohgiraffers.handlermethod.api;

import com.ohgiraffers.handlermethod.dto.ErrorResponse;
import com.ohgiraffers.handlermethod.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationException(MethodArgumentNotValidException exception,
                                                   HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage())
        );

        return new ErrorResponse(
                "INVALID_REQUEST",
                "Request validation failed",
                HttpStatus.BAD_REQUEST.value(),
                request.getRequestURI(),
                traceId(request),
                fieldErrors,
                Instant.now()
        );
    }

    @ExceptionHandler(BusinessException.class)
    public org.springframework.http.ResponseEntity<ErrorResponse> handleBusinessException(BusinessException exception,
                                                                                         HttpServletRequest request) {
        HttpStatus status = exception.errorCode().status();

        ErrorResponse response = new ErrorResponse(
                exception.errorCode().name(),
                exception.getMessage(),
                status.value(),
                request.getRequestURI(),
                traceId(request),
                Map.of(),
                Instant.now()
        );

        return org.springframework.http.ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleUnexpectedException(Exception exception,
                                                   HttpServletRequest request) {
        return new ErrorResponse(
                "INTERNAL_SERVER_ERROR",
                "Unexpected server error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI(),
                traceId(request),
                Map.of(),
                Instant.now()
        );
    }

    private String traceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");

        if (traceId == null || traceId.isBlank()) {
            return UUID.randomUUID().toString();
        }

        return traceId;
    }
}
