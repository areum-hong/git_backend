package com.gitconnect.app.domain;

import java.util.ArrayList;
import java.util.List;

public class Task {

    private final String taskId;
    private String title;
    private String summary;
    private String description;
    private TaskStatus status;
    private String source;
    private String requestedBy;
    private String requestedAt;
    private String updatedAt;
    private String lastMessage;
    private ReviewStatus reviewStatus;
    private String reviewComment;
    private String reviewedBy;
    private String reviewedAt;
    private PrStatus prStatus;
    private String prUrl;
    private int rerunCount;
    private TaskAnalysis analysis;
    private TaskLinks links;
    private final List<TaskTimelineItem> timeline = new ArrayList<>();
    private final List<TaskHistoryItem> history = new ArrayList<>();

    public Task(String taskId, String title, String summary, String description, TaskStatus status,
                String source, String requestedBy, String requestedAt, String updatedAt, String lastMessage,
                TaskAnalysis analysis, TaskLinks links, ReviewStatus reviewStatus,
                PrStatus prStatus, String prUrl, int rerunCount) {
        this.taskId = taskId;
        this.title = title;
        this.summary = summary;
        this.description = description;
        this.status = status;
        this.source = source;
        this.requestedBy = requestedBy;
        this.requestedAt = requestedAt;
        this.updatedAt = updatedAt;
        this.lastMessage = lastMessage;
        this.analysis = analysis;
        this.links = links;
        this.reviewStatus = reviewStatus;
        this.prStatus = prStatus;
        this.prUrl = prUrl;
        this.rerunCount = rerunCount;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public String getRequestedAt() {
        return requestedAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public TaskAnalysis getAnalysis() {
        return analysis;
    }

    public TaskLinks getLinks() {
        return links;
    }

    public List<TaskTimelineItem> getTimeline() {
        return List.copyOf(timeline);
    }

    public List<TaskHistoryItem> getHistory() {
        return List.copyOf(history);
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public String getReviewComment() {
        return reviewComment;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }

    public PrStatus getPrStatus() {
        return prStatus;
    }

    public String getPrUrl() {
        return prUrl;
    }

    public int getRerunCount() {
        return rerunCount;
    }

    public void addTimeline(TaskTimelineItem item) {
        timeline.add(item);
    }

    public void addHistory(TaskHistoryItem item) {
        history.add(item);
    }

    public void applyRequest(TaskRequestType requestType, String occurredAt) {
        this.status = TaskStatus.IN_PROGRESS;
        this.updatedAt = occurredAt;
        this.lastMessage = requestType + " 요청 접수";
        timeline.add(new TaskTimelineItem(TaskStatus.IN_PROGRESS, lastMessage, occurredAt, "app"));
        history.add(new TaskHistoryItem(HistoryType.STATUS_CHANGED, "app", lastMessage, occurredAt));
    }

    public void applyWebhook(TaskStatus newStatus, String message, String occurredAt, String source,
                             Boolean backendNeeded, Boolean frontendNeeded, String title, String summary,
                             String branchName, String docsPath, String sourceUrl) {
        this.status = newStatus;
        this.updatedAt = occurredAt;
        this.lastMessage = message;
        if (title != null && !title.isBlank()) {
            this.title = title;
        }
        if (summary != null && !summary.isBlank()) {
            this.summary = summary;
        }
        this.analysis = new TaskAnalysis(
                backendNeeded != null ? backendNeeded : this.analysis.backendNeeded(),
                frontendNeeded != null ? frontendNeeded : this.analysis.frontendNeeded(),
                this.analysis.backendTasks(),
                this.analysis.frontendTasks(),
                this.analysis.riskPoints()
        );
        this.links = new TaskLinks(
                branchName != null && !branchName.isBlank() ? branchName : this.links.branchName(),
                docsPath != null && !docsPath.isBlank() ? docsPath : this.links.docsPath(),
                sourceUrl != null && !sourceUrl.isBlank() ? sourceUrl : this.links.sourceUrl()
        );
        if (!hasWebhookEvent(newStatus, occurredAt, source)) {
            timeline.add(new TaskTimelineItem(newStatus, message, occurredAt, source));
            history.add(new TaskHistoryItem(HistoryType.WEBHOOK_RECEIVED, source, message, occurredAt));
        }
    }

    public void approve(String reviewer, String comment, String occurredAt) {
        this.reviewStatus = ReviewStatus.APPROVED;
        this.reviewComment = comment;
        this.reviewedBy = reviewer;
        this.reviewedAt = occurredAt;
        this.updatedAt = occurredAt;
        this.lastMessage = "승인 완료";
        history.add(new TaskHistoryItem(HistoryType.APPROVED, reviewer, comment != null && !comment.isBlank() ? comment : "작업 승인", occurredAt));
    }

    public void reject(String reviewer, String comment, String occurredAt) {
        this.reviewStatus = ReviewStatus.REJECTED;
        this.reviewComment = comment;
        this.reviewedBy = reviewer;
        this.reviewedAt = occurredAt;
        this.updatedAt = occurredAt;
        this.lastMessage = "반려 처리";
        history.add(new TaskHistoryItem(HistoryType.REJECTED, reviewer, comment != null && !comment.isBlank() ? comment : "작업 반려", occurredAt));
    }

    public void rerun(String actor, String reason, String occurredAt) {
        this.rerunCount += 1;
        this.status = TaskStatus.IN_PROGRESS;
        this.updatedAt = occurredAt;
        this.lastMessage = "재실행 요청 접수";
        this.reviewStatus = ReviewStatus.PENDING;
        timeline.add(new TaskTimelineItem(TaskStatus.IN_PROGRESS, "재실행 요청 접수", occurredAt, "app"));
        history.add(new TaskHistoryItem(HistoryType.RERUN_REQUESTED, actor, reason != null && !reason.isBlank() ? reason : "재실행 요청", occurredAt));
    }

    public void updatePrStatus(PrStatus prStatus, String prUrl, String occurredAt, String actor) {
        this.prStatus = prStatus;
        if (prUrl != null && !prUrl.isBlank()) {
            this.prUrl = prUrl;
        }
        this.updatedAt = occurredAt;
        history.add(new TaskHistoryItem(HistoryType.PR_UPDATED, actor, "PR 상태 변경: " + prStatus, occurredAt));
    }

    private boolean hasWebhookEvent(TaskStatus status, String occurredAt, String source) {
        return timeline.stream()
                .anyMatch(item -> item.status() == status
                        && item.occurredAt().equals(occurredAt)
                        && item.source().equals(source));
    }
}
