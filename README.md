# Backend 작업 공간

이 폴더는 app server 작업 영역이다. 목표는 frontend가 바로 붙일 수 있는 조회/상세/요청 API와 n8n 또는 외부 자동화가 상태를 반영할 수 있는 webhook 수신 구조를 MVP 수준으로 만드는 것이다.

## 현재 구현 상태
- `pom.xml`: Spring Boot 프로젝트 설정
- `src/main/java/com/gitconnect/app/controller`: dashboard/task/request/webhook API
- `src/main/java/com/gitconnect/app/service`: in-memory seed 기반 TaskService
- `src/main/java/com/gitconnect/app/domain`: Task, TaskStatus, TaskRequestType, TaskAnalysis, TaskLinks, TaskTimelineItem
- `src/main/java/com/gitconnect/app/dto`: API 계약 대응 DTO
- `src/main/java/com/gitconnect/app/exception`: 공통 에러 응답 처리
- 실행:
  - `cd app/backend`
  - `mvn spring-boot:run`
- 기본 포트: `8080`

## 구현 목표
- dashboard와 list 화면에 필요한 목록/카운트 데이터를 제공한다.
- detail 화면에 필요한 상세, 상태, 최근 처리 이력을 제공한다.
- form 화면에서 보내는 실행 요청을 접수하고 추적 가능한 requestId를 반환한다.
- workflow 결과를 webhook으로 받아 task 상태를 갱신한다.

## 목표 기술 기준
- Java 17
- Spring Boot 3.x
- Spring Web
- Spring Validation
- Maven
- 현재 기준 in-memory seed 서비스, 이후 H2 또는 PostgreSQL 확장 가능

## 권장 패키지 구조
```text
backend/src/main/java/com/gitconnect/app
├── controller
├── service
├── domain
├── dto
├── exception
└── config
```

## 패키지 책임
- `controller`: dashboard, task, request, review, webhook endpoint
- `service`: task 조회/갱신/요청 처리 로직
- `domain`: Task, TaskAnalysis, TaskStatus, TaskHistoryItem 등 핵심 모델
- `dto`: API 요청/응답 계약
- `exception`: 공통 예외 처리와 에러 응답
- `config`: CORS 등 기본 설정

## API 시작 범위

### 1. 조회 API
- `GET /api/dashboard/summary`
  - dashboard 상단 카드용 요약 수치 반환
- `GET /api/tasks`
  - list 화면용 페이지네이션 목록 반환
- `GET /api/tasks/{taskId}`
  - detail 화면 기본 정보와 분석 결과 반환
- `GET /api/tasks/{taskId}/status`
  - detail 화면 상태 타임라인과 최근 메시지 반환

### 2. 실행 요청 API
- `POST /api/task-requests`
  - form 화면에서 실행 또는 재처리 요청 생성
  - 성공 시 `202 Accepted`와 `requestId` 반환

### 3. webhook 수신 API
- `POST /api/webhooks/tasks`
  - n8n 또는 외부 자동화가 task 상태 변경을 push
  - frontend 직접 호출 대상은 아니며 backend 내부 동기화용

## Domain 초안

### `Task`
- 식별: `taskId`
- 기본 정보: `title`, `summary`, `description`, `source`, `sourceUrl`, `requestedBy`, `requestedAt`
- 분석 결과: `backendNeeded`, `frontendNeeded`, `backendTasks`, `frontendTasks`, `riskPoints`
- 연결 정보: `branchName`, `docsPath`
- 상태 정보: `status`, `lastMessage`, `updatedAt`

### `TaskExecutionRequest`
- 식별: `requestId`
- 연관: `taskId`
- 요청 정보: `requestType`, `requestedBy`, `note`
- 처리 정보: `status`, `createdAt`

### `TaskStatusEvent`
- 연관: `taskId`
- 이벤트 정보: `status`, `message`, `occurredAt`, `source`
- 목적: 상세 화면의 타임라인과 webhook 갱신 이력 기록

### `TaskStatus`
- 허용값: `CREATED`, `ANALYZED`, `BRANCH_CREATED`, `DOC_CREATED`, `IN_PROGRESS`, `DONE`, `FAILED`

### `TaskRequestType`
- 허용값: `RUN`, `RETRY`
- 목적: form 화면에서 오는 요청 유형을 enum으로 고정

## 화면 기준 backend 책임
- dashboard: 상태별 집계와 최근 업데이트 task 5건 이하를 반환한다.
- list: 검색/상태 필터/페이지네이션을 지원한다.
- detail: task 기본 정보, 분석 결과, 연결 정보, 상태 요약을 한 번에 반환한다.
- form: 요청 접수 결과만 반환하고 장시간 실행 결과를 기다리지 않는다.
- webhook: 외부 시스템이 보낸 상태 변경을 내부 task/timeline 형태로 정규화한다.

## Application service 후보
- `DashboardQueryService`
- `TaskQueryService`
- `TaskStatusQueryService`
- `TaskRequestCommandService`
- `TaskWebhookCommandService`

## 저장 모델 최소 기준
- `tasks`
  - `task_id`, `title`, `summary`, `description`, `status`
  - `backend_needed`, `frontend_needed`
  - `branch_name`, `docs_path`
  - `source`, `source_url`, `requested_by`, `requested_at`
  - `last_message`, `updated_at`
- `task_status_events`
  - `id`, `task_id`, `status`, `message`, `source`, `occurred_at`
- `task_requests`
  - `request_id`, `task_id`, `request_type`, `requested_by`, `note`, `status`, `created_at`

## seed 데이터 권장 세트
- `TASK-001`
  - `status=CREATED`
  - `backend_needed=true`
  - `frontend_needed=false`
  - 목적: 생성 직후 기본 응답 확인
- `TASK-002`
  - `status=IN_PROGRESS`
  - `backend_needed=true`
  - `frontend_needed=true`
  - `last_message=backend 구현 진행 중`
  - 목적: dashboard/list/detail 기본 happy path
- `TASK-003`
  - `status=DONE`
  - `backend_needed=false`
  - `frontend_needed=true`
  - `last_message=정상 처리 완료`
  - 목적: 완료 상태 렌더링 확인
- `TASK-004`
  - `status=FAILED`
  - `backend_needed=true`
  - `frontend_needed=true`
  - `last_message=branch 생성 실패`
  - 목적: 오류 응답과 retry 요청 확인

## 상태 이벤트 seed 예시
- `TASK-002`
  - `CREATED -> ANALYZED -> DOC_CREATED -> IN_PROGRESS`
- `TASK-004`
  - `CREATED -> ANALYZED -> IN_PROGRESS -> FAILED`
- 최소 2개 task에는 timeline이 존재하도록 seed를 준비한다.

## 첫 구현 단위
- `DashboardSummaryResponse`, `TaskListResponse`, `TaskDetailResponse`, `TaskStatusResponse`, `CreateTaskRequestResponse`, `TaskWebhookUpdateResponse` DTO를 [api-contract.md](/Users/hong-aleum/areum_project/gitconnect/app/docs/api-contract.md)와 동일한 이름으로 만든다.
- `TaskStatus` enum과 공통 에러 응답을 먼저 고정한다.
- `TaskRequestType` enum과 `CreateTaskRequestPayload`, `TaskWebhookUpdatePayload` validation을 함께 고정한다.
- in-memory repository 또는 H2 기반 저장소로 먼저 동작시킨다.
- webhook 수신 시 `taskId` 기준 upsert와 상태 이벤트 append만 처리한다.

## 첫 작업 체크리스트
1. `TaskStatus`, `TaskRequestType` enum 정의
2. 목록/상세/상태/요청/webhook DTO 정의
3. 공통 예외 응답과 `@ControllerAdvice` 정의
4. in-memory fixture 또는 H2 seed 데이터 준비
5. `GET /api/tasks`, `GET /api/tasks/{taskId}` 구현
6. `GET /api/tasks/{taskId}/status`, `POST /api/task-requests` 구현
7. `POST /api/webhooks/tasks` 구현
8. frontend fixture와 응답 shape 비교

## 구현 검증 체크리스트
- `GET /api/dashboard/summary`가 `statusCounts`의 모든 키를 반환한다.
- `GET /api/tasks`가 빈 목록일 때도 `items: []`를 반환한다.
- `GET /api/tasks/{taskId}`가 `task`, `analysis`, `links`, `status` 4개 섹션을 모두 반환한다.
- `GET /api/tasks/{taskId}/status`가 timeline 빈 배열을 허용한다.
- `POST /api/task-requests`가 `RUN`, `RETRY` 외 값을 거부한다.
- `POST /api/webhooks/tasks`가 `taskId`, `status`, `occurredAt`, `source` 누락 시 400을 반환한다.

## Controller 체크리스트
- query parameter 검증: `status`, `keyword`, `page`, `size`
- path variable 검증: `taskId`
- request body 검증: `requestType`, `requestedBy`
- 존재하지 않는 task는 `404 TASK_NOT_FOUND`
- 잘못된 상태값은 `400 INVALID_STATUS`
- webhook payload 필수값 누락은 `400 INVALID_WEBHOOK_PAYLOAD`

## Response 규칙
- 목록 응답은 `items`, `page`, `size`, `totalElements`, `totalPages`를 포함한다.
- 상세 응답은 화면 표시용 섹션을 바로 그릴 수 있게 중첩 객체를 유지한다.
- 상태 응답은 `timeline` 배열을 항상 반환하고, 없으면 빈 배열을 반환한다.
- 에러 응답은 `code`, `message`, `timestamp`, `path`를 공통으로 사용한다.
- 조회 API는 `200 OK`, 요청 접수/webhook 수신은 `202 Accepted`를 사용한다.

## Webhook 메모
- webhook path 상세 공개 URL과 인증 방식은 infra/n8n 확정이 필요하다.
- 현재 문서에서는 payload shape와 backend 처리 책임만 고정한다.
- 중복 이벤트가 들어와도 같은 `taskId`와 `occurredAt` 기준으로 방어할 수 있게 설계한다.
- webhook 수신 시 없는 taskId는 생성해서 upsert 처리한다.

## 비범위
- 실제 GitHub branch 생성
- Slack 발송
- Notion 원본 데이터 직접 조회
- 장기 보관용 감사 로그 체계
- 인증/인가 고도화

## 시작 순서
1. [app/docs/api-contract.md](/Users/hong-aleum/areum_project/gitconnect/app/docs/api-contract.md) 기준 DTO와 enum 정의
2. 목록/상세/상태 조회 API 구현
3. 실행 요청 API 구현
4. webhook 수신 API와 상태 이벤트 적재 구현
5. frontend mock과 응답 비교
