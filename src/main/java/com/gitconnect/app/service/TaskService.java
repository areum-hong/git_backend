package com.gitconnect.app.service;

import com.gitconnect.app.domain.Task;
import com.gitconnect.app.domain.TaskAnalysis;
import com.gitconnect.app.domain.TaskLinks;
import com.gitconnect.app.domain.TaskHistoryItem;
import com.gitconnect.app.domain.PrStatus;
import com.gitconnect.app.domain.ReviewStatus;
import com.gitconnect.app.domain.TaskRequestType;
import com.gitconnect.app.domain.TaskStatus;
import com.gitconnect.app.domain.TaskTimelineItem;
import com.gitconnect.app.dto.TaskApprovalPayload;
import com.gitconnect.app.dto.TaskApprovalResponse;
import com.gitconnect.app.dto.CreateTaskRequestPayload;
import com.gitconnect.app.dto.CreateTaskRequestResponse;
import com.gitconnect.app.dto.DashboardSummaryResponse;
import com.gitconnect.app.dto.TaskDetailResponse;
import com.gitconnect.app.dto.TaskHistoryResponse;
import com.gitconnect.app.dto.TaskListResponse;
import com.gitconnect.app.dto.TaskRerunPayload;
import com.gitconnect.app.dto.TaskRerunResponse;
import com.gitconnect.app.dto.TaskStatusResponse;
import com.gitconnect.app.dto.TaskSummaryResponse;
import com.gitconnect.app.dto.TaskWebhookUpdatePayload;
import com.gitconnect.app.dto.TaskWebhookUpdateResponse;
import com.gitconnect.app.exception.ApiException;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TaskService {

    private final Map<String, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicInteger requestSequence = new AtomicInteger(1);

    @PostConstruct
    void init() {
        seedTask("TASK-001", "사용자 활동 요약 화면 추가", "frontend 대시보드와 목록 화면이 필요한 작업",
                "대시보드와 목록 화면에서 task 상태를 빠르게 확인할 수 있게 한다.",
                TaskStatus.CREATED, "task 생성 완료",
                new TaskAnalysis(true, false, List.of("목록 조회 API 정의"), List.of(), List.of("상태 집계 기준 확인 필요")),
                List.of(new TaskTimelineItem(TaskStatus.CREATED, "task 생성 완료", "2026-03-13T09:00:00+09:00", "notion")),
                "2026-03-13T09:00:00+09:00");

        seedTask("TASK-002", "알림 목록 조회 API 및 화면 추가", "backend API와 frontend 목록 화면 구현이 모두 필요한 작업",
                "알림 목록 화면과 조회 API를 같이 구현한다.",
                TaskStatus.IN_PROGRESS, "backend 구현 진행 중",
                new TaskAnalysis(true, true, List.of("알림 목록 조회 API 구현", "페이지네이션 조건 정의"),
                        List.of("알림 목록 테이블 구현", "필터 UI 구현"), List.of("기존 목록 응답 필드와 충돌 가능성")),
                List.of(
                        new TaskTimelineItem(TaskStatus.CREATED, "task 생성", "2026-03-13T09:05:00+09:00", "notion"),
                        new TaskTimelineItem(TaskStatus.ANALYZED, "AI 분석 완료", "2026-03-13T09:10:00+09:00", "n8n"),
                        new TaskTimelineItem(TaskStatus.DOC_CREATED, "문서 생성 완료", "2026-03-13T09:20:00+09:00", "n8n"),
                        new TaskTimelineItem(TaskStatus.IN_PROGRESS, "backend 구현 진행 중", "2026-03-13T09:45:00+09:00", "app")
                ),
                "2026-03-13T09:45:00+09:00");

        seedTask("TASK-003", "완료 상태 예시 task", "완료된 task를 화면에 표시하기 위한 샘플",
                "DONE 상태 badge와 타임라인을 검증한다.",
                TaskStatus.DONE, "정상 처리 완료",
                new TaskAnalysis(false, true, List.of(), List.of("완료 상태 UI 확인"), List.of()),
                List.of(
                        new TaskTimelineItem(TaskStatus.CREATED, "task 생성", "2026-03-13T08:30:00+09:00", "notion"),
                        new TaskTimelineItem(TaskStatus.DONE, "정상 처리 완료", "2026-03-13T10:15:00+09:00", "n8n")
                ),
                "2026-03-13T10:15:00+09:00");

        seedTask("TASK-004", "실패 상태 예시 task", "FAILED 상태와 retry 요청을 검증하기 위한 샘플",
                "실패 메시지 노출과 재시도 요청 흐름을 검증한다.",
                TaskStatus.FAILED, "branch 생성 실패",
                new TaskAnalysis(true, true, List.of("webhook 오류 처리 구현"),
                        List.of("실패 상태 배지와 재시도 폼 구현"), List.of("branch 생성 실패 시 재처리 정책 필요")),
                List.of(
                        new TaskTimelineItem(TaskStatus.CREATED, "task 생성", "2026-03-13T08:50:00+09:00", "notion"),
                        new TaskTimelineItem(TaskStatus.FAILED, "branch 생성 실패", "2026-03-13T10:20:00+09:00", "n8n")
                ),
                "2026-03-13T10:20:00+09:00");
    }

    private void seedTask(String taskId, String title, String summary, String description, TaskStatus status,
                          String lastMessage, TaskAnalysis analysis, List<TaskTimelineItem> timeline, String updatedAt) {
        Task task = new Task(
                taskId,
                title,
                summary,
                description,
                status,
                "notion",
                "coordinator",
                timeline.get(0).occurredAt(),
                updatedAt,
                lastMessage,
                analysis,
                new TaskLinks("feature/" + taskId.toLowerCase(), "docs/tasks/" + taskId + ".md", "https://placeholder.notion.so/task/" + taskId),
                taskId.equals("TASK-004") ? ReviewStatus.REJECTED : (taskId.equals("TASK-003") ? ReviewStatus.APPROVED : ReviewStatus.PENDING),
                taskId.equals("TASK-003") ? PrStatus.MERGED : (taskId.equals("TASK-004") ? PrStatus.CLOSED : (taskId.equals("TASK-002") ? PrStatus.OPEN : PrStatus.NOT_CREATED)),
                "https://github.com/ORG_NAME/" + (analysis.frontendNeeded() ? "frontend-repo" : "backend-repo")
                        + "/pull/" + taskId.substring(taskId.lastIndexOf('-') + 1),
                taskId.equals("TASK-004") ? 1 : 0
        );
        timeline.forEach(task::addTimeline);
        task.addHistory(new TaskHistoryItem(com.gitconnect.app.domain.HistoryType.STATUS_CHANGED, "system", lastMessage, updatedAt));
        tasks.put(taskId, task);
    }

    public DashboardSummaryResponse getDashboardSummary() {
        Map<String, Integer> statusCounts = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            statusCounts.put(status.name(), 0);
        }
        List<TaskSummaryResponse> items = tasks.values().stream()
                .map(this::toSummary)
                .sorted(Comparator.comparing(TaskSummaryResponse::updatedAt).reversed())
                .toList();

        items.forEach(item -> statusCounts.compute(item.status().name(), (key, value) -> value + 1));
        int pendingApprovalCount = (int) tasks.values().stream().filter(task -> task.getReviewStatus() == ReviewStatus.PENDING).count();
        int openPrCount = (int) tasks.values().stream().filter(task -> task.getPrStatus() == PrStatus.OPEN).count();
        int failedTaskCount = (int) tasks.values().stream().filter(task -> task.getStatus() == TaskStatus.FAILED).count();
        return new DashboardSummaryResponse(items.size(), statusCounts, pendingApprovalCount, openPrCount, failedTaskCount,
                items.stream().limit(5).toList(), OffsetDateTime.now().toString());
    }

    public TaskListResponse getTasks(String status, String keyword, int page, int size) {
        validateListQuery(status, page, size);
        List<TaskSummaryResponse> filtered = tasks.values().stream()
                .filter(task -> status == null || status.isBlank() || task.getStatus().name().equals(status))
                .filter(task -> keyword == null || keyword.isBlank()
                        || task.getTaskId().toLowerCase().contains(keyword.toLowerCase())
                        || task.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || task.getSummary().toLowerCase().contains(keyword.toLowerCase()))
                .map(this::toSummary)
                .sorted(Comparator.comparing(TaskSummaryResponse::updatedAt).reversed())
                .toList();

        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());
        int totalPages = filtered.isEmpty() ? 0 : (int) Math.ceil((double) filtered.size() / size);
        return new TaskListResponse(filtered.subList(fromIndex, toIndex), page, size, filtered.size(), totalPages);
    }

    public TaskDetailResponse getTaskDetail(String taskId) {
        Task task = requireTask(taskId);
        return new TaskDetailResponse(
                new TaskDetailResponse.TaskInfo(task.getTaskId(), task.getTitle(), task.getSummary(), task.getDescription(),
                        task.getStatus(), task.getSource(), task.getRequestedBy(), task.getRequestedAt(), task.getUpdatedAt()),
                task.getAnalysis(),
                task.getLinks(),
                new TaskDetailResponse.StatusInfo(task.getStatus(), task.getLastMessage()),
                new TaskDetailResponse.ReviewInfo(task.getReviewStatus(), task.getReviewedBy(), task.getReviewedAt(), task.getReviewComment()),
                new TaskDetailResponse.PrInfo(task.getPrStatus(), task.getPrUrl(), task.getRerunCount())
        );
    }

    public TaskStatusResponse getTaskStatus(String taskId) {
        Task task = requireTask(taskId);
        return new TaskStatusResponse(taskId, task.getStatus(), task.getLastMessage(), task.getTimeline(), task.getUpdatedAt());
    }

    public CreateTaskRequestResponse createTaskRequest(CreateTaskRequestPayload payload) {
        Task task = requireTask(payload.taskId());
        String requestedAt = OffsetDateTime.now().toString();
        task.applyRequest(payload.requestType(), requestedAt);
        return new CreateTaskRequestResponse(
                "REQ-%03d".formatted(requestSequence.getAndIncrement()),
                task.getTaskId(),
                payload.requestType(),
                TaskStatus.IN_PROGRESS,
                "요청이 접수되었습니다.",
                requestedAt
        );
    }

    public TaskWebhookUpdateResponse applyWebhook(TaskWebhookUpdatePayload payload) {
        Task task = tasks.computeIfAbsent(payload.taskId(), taskId -> new Task(
                taskId,
                payload.title() != null ? payload.title() : taskId,
                payload.summary() != null ? payload.summary() : "webhook으로 생성된 task",
                payload.summary() != null ? payload.summary() : "외부 이벤트로 생성된 task",
                payload.status(),
                payload.source(),
                "webhook",
                payload.occurredAt(),
                payload.occurredAt(),
                payload.message() != null ? payload.message() : "webhook 상태 수신",
                new TaskAnalysis(Boolean.TRUE.equals(payload.backendNeeded()), Boolean.TRUE.equals(payload.frontendNeeded()),
                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>()),
                new TaskLinks(
                        payload.branchName() != null ? payload.branchName() : "feature/" + taskId.toLowerCase(),
                        payload.docsPath() != null ? payload.docsPath() : "docs/tasks/" + taskId + ".md",
                        payload.sourceUrl() != null ? payload.sourceUrl() : ""
                ),
                ReviewStatus.PENDING,
                PrStatus.NOT_CREATED,
                "",
                0
        ));

        task.applyWebhook(
                payload.status(),
                payload.message() != null ? payload.message() : "webhook 상태 수신",
                payload.occurredAt(),
                payload.source(),
                payload.backendNeeded(),
                payload.frontendNeeded(),
                payload.title(),
                payload.summary(),
                payload.branchName(),
                payload.docsPath(),
                payload.sourceUrl()
        );
        return new TaskWebhookUpdateResponse(task.getTaskId(), true, task.getStatus(), task.getUpdatedAt());
    }

    public TaskApprovalResponse reviewTask(String taskId, TaskApprovalPayload payload) {
        Task task = requireTask(taskId);
        String occurredAt = OffsetDateTime.now().toString();
        if (payload.decision() == TaskApprovalPayload.Decision.APPROVE) {
            task.approve(payload.reviewer(), payload.comment(), occurredAt);
            if (task.getPrStatus() == PrStatus.NOT_CREATED) {
                task.updatePrStatus(PrStatus.OPEN, task.getPrUrl(), occurredAt, payload.reviewer());
            }
            return new TaskApprovalResponse(taskId, task.getReviewStatus(), payload.reviewer(), occurredAt, "작업이 승인되었습니다.");
        }
        task.reject(payload.reviewer(), payload.comment(), occurredAt);
        return new TaskApprovalResponse(taskId, task.getReviewStatus(), payload.reviewer(), occurredAt, "작업이 반려되었습니다.");
    }

    public TaskRerunResponse rerunTask(String taskId, TaskRerunPayload payload) {
        Task task = requireTask(taskId);
        String occurredAt = OffsetDateTime.now().toString();
        task.rerun(payload.requestedBy(), payload.reason(), occurredAt);
        return new TaskRerunResponse(taskId, task.getStatus(), task.getRerunCount(), occurredAt, "재실행 요청이 접수되었습니다.");
    }

    public TaskHistoryResponse getTaskHistory(String taskId) {
        Task task = requireTask(taskId);
        return new TaskHistoryResponse(taskId, task.getHistory());
    }

    private Task requireTask(String taskId) {
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new ApiException("TASK_NOT_FOUND", "해당 작업을 찾을 수 없습니다.", HttpStatus.NOT_FOUND);
        }
        return task;
    }

    private void validateListQuery(String status, int page, int size) {
        if (status != null && !status.isBlank()) {
            try {
                TaskStatus.valueOf(status);
            } catch (IllegalArgumentException exception) {
                throw new ApiException("INVALID_STATUS", "허용하지 않는 상태값입니다.", HttpStatus.BAD_REQUEST);
            }
        }
        if (page < 0 || size < 1 || size > 100) {
            throw new ApiException("INVALID_PAGING_REQUEST", "page 또는 size 값이 올바르지 않습니다.", HttpStatus.BAD_REQUEST);
        }
    }

    private TaskSummaryResponse toSummary(Task task) {
        return new TaskSummaryResponse(
                task.getTaskId(),
                task.getTitle(),
                task.getSummary(),
                task.getStatus(),
                task.getReviewStatus(),
                task.getPrStatus(),
                task.getAnalysis().backendNeeded(),
                task.getAnalysis().frontendNeeded(),
                task.getRerunCount(),
                task.getUpdatedAt()
        );
    }
}
