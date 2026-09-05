# Review Checklist

## Main Flow

- [ ] JSON request body enters the server.
- [ ] `@RequestBody` converts JSON into `AiTaskCreateRequest`.
- [ ] `@Valid` checks request DTO constraints.
- [ ] `AiTaskController` delegates work to `AiTaskService`.
- [ ] `AiTaskService` returns success or throws `BusinessException`.
- [ ] `ApiExceptionHandler` converts exceptions into `ErrorResponse`.
- [ ] Every API failure uses the same JSON error response shape.

## Error Contract

- [ ] `code` tells the client what kind of error happened.
- [ ] `message` gives a human-readable explanation.
- [ ] `status` matches the HTTP status code.
- [ ] `path` shows which API failed.
- [ ] `traceId` helps logs and monitoring connect one request.
- [ ] `fieldErrors` explains invalid request fields.
- [ ] `timestamp` records when the error happened.

## Error Scenarios

- [ ] Empty fields return `INVALID_REQUEST`.
- [ ] Unknown task id returns `RESOURCE_NOT_FOUND`.
- [ ] Blocked task type returns `BUSINESS_RULE_VIOLATION`.
- [ ] Simulated external AI failure returns `EXTERNAL_AI_API_FAILED`.

## One-Line Memory

```text
실무형 REST API는 성공 응답뿐 아니라 실패 응답도 공통 ErrorResponse 계약으로 설계한다.
```
