# Spring Boot API Error Contract Practice

<!-- BACKEND_SERIES:START -->
## Spring Boot Development Series

Related public projects from Java/JDBC foundations through Spring Boot APIs, observability, and applied AI backends, including the Python companion and async-refactor design. **The bold row is this repository.** Every project link opens `main`.

| Focus | Project | What it covers |
| --- | --- | --- |
| Java 21 foundation | [Cafe Order: JDBC/MySQL and Virtual Threads](https://github.com/ai-agent-orchestrator/java21-cafe-order-virtual-thread/tree/main) | Order persistence, JDBC CRUD, foreign keys, and virtual-thread execution traces. |
| JSON request/response | [Spring Boot JSON RequestBody Practice](https://github.com/ai-agent-orchestrator/spring-boot-json-requestbody-practice/tree/main) | JSON-to-record DTO mapping, validation, controller/service separation, and virtual-thread request handling. |
| **Error contracts · current project** | **[Spring Boot API Error Contract Practice](https://github.com/ai-agent-orchestrator/spring-boot-api-error-contract-practice/tree/main)** | Predictable JSON errors for validation, business rules, and external API failures, with error codes and trace IDs. |
| Monitoring foundations | [Spring Boot REST API Monitoring Practice](https://github.com/ai-agent-orchestrator/spring-boot-rest-api-monitoring-practice/tree/main) | Actuator and Micrometer metrics, Prometheus collection, and the Grafana/alerting workflow. |
| JPA N+1 experiment | [Spring Boot JPA N+1 Observability Practice](https://github.com/ai-agent-orchestrator/spring-boot-api-observability-practice/tree/main) | Compare lazy loading with fetch join through Postman, SQL logs, and Prometheus SQL-count metrics. |
| Integrated security observability | [AI Agent Security Observability Lab](https://github.com/ai-agent-orchestrator/ai-agent-security-observability-lab/tree/main) | Develop the N+1 cost-signal baseline into agent behavior metrics, combined risk patterns, and a guardrail-ready policy checker. |
| Spring Boot + React integration | [Legal Procedure Viewer Assignment](https://github.com/ai-agent-orchestrator/legal-procedure-viewer-assignment/tree/main) | Legal reference APIs, a React viewer, JWT access rules, and Postman contracts. |
| Applied AI backend | [Legal AI Intake System](https://github.com/ai-agent-orchestrator/legal-ai-intake-system/tree/main) | Legal intake workflows with layered security, staged cost accounting, failure handling, and an operator dashboard. |
| Python companion | [Legal Intake FastAPI Lab](https://github.com/ai-agent-orchestrator/legal-intake-fastapi-lab/tree/main) | FastAPI intake, security actions, and legal marketing workflows alongside the Spring-based projects. |
| Async refactor design | [Spring Boot Virtual Threads + FastAPI asyncio](https://github.com/ai-agent-orchestrator/spring-fastapi-async-refactor/tree/main) | Design, study notes, and phase specifications for virtual threads, asyncio, timeouts, and concurrency limits. Implementation is separate from this design repository. |

<!-- BACKEND_SERIES:END -->

## Why This Project Exists

This project is a small Spring Boot practice project for studying REST API error response design.

The main point is not only making a successful JSON API. The main point is learning how a backend server gives predictable JSON error responses when a request fails.

```text
JSON 요청
→ @RequestBody
→ Request DTO
→ @Valid 검증
→ Controller
→ Service
→ 예외 발생
→ ApiExceptionHandler
→ ErrorResponse
→ 공통 JSON 에러 응답
```

## Study Goal

Spring Boot에서 JSON 요청이 `@RequestBody`를 통해 Java 21 `record` DTO로 변환되고, `@Valid` 검증을 거친 뒤, Service 계층에서 성공 또는 실패 흐름으로 나뉘는 구조를 학습한다.

특히 실패 흐름에서는 모든 예외가 `ErrorResponse`라는 공통 JSON 응답 계약으로 변환되는 방식을 중점적으로 읽는다.

## Tech Focus

- Java 21
- Spring Boot
- Virtual Thread
- REST API
- JSON request/response
- `@RequestBody`
- `@Valid`
- Java `record` DTO
- Service layer
- Business exception
- Error code
- `@RestControllerAdvice`
- Common JSON error response

## Main API

### Create AI Task

```http
POST /api/ai-tasks
Content-Type: application/json
```

Request JSON:

```json
{
  "userId": "u01",
  "taskType": "SUMMARY",
  "inputText": "긴 문서를 요약해줘",
  "priority": 3
}
```

Success response:

```json
{
  "taskId": "task-001",
  "status": "ACCEPTED",
  "message": "u01님의 SUMMARY 작업 요청을 접수했습니다.",
  "thread": "VirtualThread[...]"
}
```

### Find AI Task

```http
GET /api/ai-tasks/task-001
```

Success response:

```json
{
  "taskId": "task-001",
  "status": "COMPLETED",
  "message": "AI task processing completed",
  "thread": "VirtualThread[...]"
}
```

## Error Response Contract

All API failures should return the same JSON shape.

```java
public record ErrorResponse(
        String code,
        String message,
        int status,
        String path,
        String traceId,
        Map<String, String> fieldErrors,
        Instant timestamp
) {
}
```

Field meaning:

```text
code        = program-readable error code
message     = human-readable error message
status      = HTTP status code
path        = failed API path
traceId     = request tracking id
fieldErrors = validation failure details
timestamp   = error time
```

## Error Scenarios

### 1. Validation Error

Invalid request:

```json
{
  "userId": "",
  "taskType": "",
  "inputText": "",
  "priority": 0
}
```

Response:

```json
{
  "code": "INVALID_REQUEST",
  "message": "Request validation failed",
  "status": 400,
  "path": "/api/ai-tasks",
  "traceId": "generated-or-request-header-value",
  "fieldErrors": {
    "userId": "userId is required",
    "taskType": "taskType is required",
    "inputText": "inputText is required",
    "priority": "priority must be greater than or equal to 1"
  },
  "timestamp": "2026-09-05T..."
}
```

### 2. Business Rule Violation

Request:

```json
{
  "userId": "u01",
  "taskType": "BLOCKED",
  "inputText": "처리하면 안 되는 업무 규칙",
  "priority": 3
}
```

Response:

```json
{
  "code": "BUSINESS_RULE_VIOLATION",
  "message": "BLOCKED task type cannot be accepted",
  "status": 400,
  "path": "/api/ai-tasks",
  "traceId": "generated-or-request-header-value",
  "fieldErrors": {},
  "timestamp": "2026-09-05T..."
}
```

### 3. External AI API Failure

Request:

```json
{
  "userId": "u01",
  "taskType": "FAIL_AI",
  "inputText": "외부 AI 서버 실패를 흉내낸다",
  "priority": 3
}
```

Response:

```json
{
  "code": "EXTERNAL_AI_API_FAILED",
  "message": "External AI API request failed",
  "status": 502,
  "path": "/api/ai-tasks",
  "traceId": "generated-or-request-header-value",
  "fieldErrors": {},
  "timestamp": "2026-09-05T..."
}
```

### 4. Resource Not Found

Request:

```http
GET /api/ai-tasks/unknown-task
```

Response:

```json
{
  "code": "RESOURCE_NOT_FOUND",
  "message": "AI task was not found. taskId = unknown-task",
  "status": 404,
  "path": "/api/ai-tasks/unknown-task",
  "traceId": "generated-or-request-header-value",
  "fieldErrors": {},
  "timestamp": "2026-09-05T..."
}
```

## Important Files To Read

### `AiTaskController.java`

```java
@PostMapping
public AiTaskResponse createTask(@Valid @RequestBody AiTaskCreateRequest request) {
    return aiTaskService.createTask(request);
}
```

This is the REST API entrance.

```text
JSON body
→ @RequestBody
→ AiTaskCreateRequest
→ @Valid
→ AiTaskService
```

### `AiTaskCreateRequest.java`

This is the request DTO. It defines the API request contract.

```java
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
```

### `AiTaskService.java`

This is where success and business failure are separated.

```java
if ("BLOCKED".equalsIgnoreCase(request.taskType())) {
    throw new BusinessException(
            ErrorCode.BUSINESS_RULE_VIOLATION,
            "BLOCKED task type cannot be accepted"
    );
}
```

The service throws a business exception when the request violates an application rule.

### `BusinessException.java`

This exception carries an `ErrorCode`.

```java
public BusinessException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
}
```

### `ErrorCode.java`

This enum connects error names to HTTP status codes.

```java
RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND),
BUSINESS_RULE_VIOLATION(HttpStatus.BAD_REQUEST),
EXTERNAL_AI_API_FAILED(HttpStatus.BAD_GATEWAY);
```

### `ApiExceptionHandler.java`

This file converts exceptions into `ErrorResponse` JSON.

```java
@RestControllerAdvice
public class ApiExceptionHandler {
}
```

Meaning:

```text
Controller에서 발생한 예외를 한 곳에서 잡고,
HTML 화면이 아니라 JSON 에러 응답으로 바꾼다.
```

## How To Run

```powershell
./gradlew bootRun
```

Create task:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/ai-tasks" -Method Post -ContentType "application/json" -Body '{"userId":"u01","taskType":"SUMMARY","inputText":"긴 문서를 요약해줘","priority":3}'
```

Validation error:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/ai-tasks" -Method Post -ContentType "application/json" -Body '{"userId":"","taskType":"","inputText":"","priority":0}'
```

Business rule error:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/ai-tasks" -Method Post -ContentType "application/json" -Body '{"userId":"u01","taskType":"BLOCKED","inputText":"업무 규칙 위반","priority":3}'
```

External AI API error:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/ai-tasks" -Method Post -ContentType "application/json" -Body '{"userId":"u01","taskType":"FAIL_AI","inputText":"외부 AI 실패 흉내","priority":3}'
```

Not found error:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/ai-tasks/unknown-task" -Method Get
```

## PM Study Notes

API quality is not only about success responses.

PMs and architects should also check:

- What error code is returned
- Whether the frontend can display field-level errors
- Whether external API failures are separated from user input failures
- Whether a traceId exists for logs and monitoring
- Whether every API failure has the same JSON shape

## One-Line Summary

This project practices a Spring Boot REST API where JSON requests are validated and every failure is converted into a predictable common JSON `ErrorResponse`.
