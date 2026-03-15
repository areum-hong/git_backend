package com.gitconnect.app.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnDashboardSummary() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks").value(4))
                .andExpect(jsonPath("$.statusCounts.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$.pendingApprovalCount").value(2))
                .andExpect(jsonPath("$.recentTasks[0].taskId").exists());
    }

    @Test
    void shouldFilterTasksByStatus() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "FAILED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].taskId").value("TASK-004"));
    }

    @Test
    void shouldReturnTaskDetail() throws Exception {
        mockMvc.perform(get("/api/tasks/TASK-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.taskId").value("TASK-002"))
                .andExpect(jsonPath("$.analysis.backendNeeded").value(true))
                .andExpect(jsonPath("$.status.current").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.review.reviewStatus").value("PENDING"))
                .andExpect(jsonPath("$.pr.prStatus").value("OPEN"));
    }

    @Test
    void shouldCreateTaskRequest() throws Exception {
        mockMvc.perform(post("/api/task-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "taskId": "TASK-004",
                                  "requestType": "RETRY",
                                  "requestedBy": "tester",
                                  "note": "retry request"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.taskId").value("TASK-004"))
                .andExpect(jsonPath("$.requestType").value("RETRY"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void shouldUpsertWebhookTask() throws Exception {
        mockMvc.perform(post("/api/webhooks/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "taskId": "TASK-999",
                                  "title": "Webhook 생성 task",
                                  "summary": "외부 workflow로 생성된 task",
                                  "status": "DONE",
                                  "backendNeeded": true,
                                  "frontendNeeded": false,
                                  "branchName": "feature/task-999",
                                  "docsPath": "docs/tasks/TASK-999.md",
                                  "sourceUrl": "https://placeholder.notion.so/task/TASK-999",
                                  "message": "workflow 처리 완료",
                                  "occurredAt": "2026-03-13T12:00:00+09:00",
                                  "source": "n8n"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.taskId").value("TASK-999"))
                .andExpect(jsonPath("$.accepted").value(true))
                .andExpect(jsonPath("$.status").value("DONE"));

        mockMvc.perform(get("/api/tasks/TASK-999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.title").value("Webhook 생성 task"))
                .andExpect(jsonPath("$.status.current").value("DONE"));
    }

    @Test
    void shouldIgnoreDuplicateWebhookEventInTimeline() throws Exception {
        String payload = """
                {
                  "taskId": "TASK-002",
                  "title": "알림 목록 조회 API 및 화면 추가",
                  "summary": "backend API와 frontend 목록 화면 구현이 모두 필요한 작업",
                  "status": "IN_PROGRESS",
                  "backendNeeded": true,
                  "frontendNeeded": true,
                  "branchName": "feature/task-002",
                  "docsPath": "docs/tasks/TASK-002.md",
                  "sourceUrl": "https://placeholder.notion.so/task/TASK-002",
                  "message": "backend 구현 진행 중",
                  "occurredAt": "2026-03-13T09:45:00+09:00",
                  "source": "app"
                }
                """;

        mockMvc.perform(post("/api/webhooks/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.taskId").value("TASK-002"))
                .andExpect(jsonPath("$.updatedAt").value("2026-03-13T09:45:00+09:00"));

        mockMvc.perform(post("/api/webhooks/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.taskId").value("TASK-002"))
                .andExpect(jsonPath("$.updatedAt").value("2026-03-13T09:45:00+09:00"));

        mockMvc.perform(get("/api/tasks/TASK-002/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timeline.length()").value(4))
                .andExpect(jsonPath("$.timeline[3].status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.timeline[3].occurredAt").value("2026-03-13T09:45:00+09:00"));

        mockMvc.perform(get("/api/tasks/TASK-002/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void shouldApproveTask() throws Exception {
        mockMvc.perform(post("/api/tasks/TASK-001/approval")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APPROVE",
                                  "reviewer": "operator",
                                  "comment": "운영 승인"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewStatus").value("APPROVED"));

        mockMvc.perform(get("/api/tasks/TASK-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.review.reviewStatus").value("APPROVED"));
    }

    @Test
    void shouldRerunTask() throws Exception {
        mockMvc.perform(post("/api/tasks/TASK-004/rerun")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "requestedBy": "operator",
                                  "reason": "실패 후 재실행"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.taskId").value("TASK-004"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.rerunCount").value(2));
    }

    @Test
    void shouldReturnTaskHistory() throws Exception {
        mockMvc.perform(get("/api/tasks/TASK-002/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value("TASK-002"))
                .andExpect(jsonPath("$.items[0].type").exists());
    }
}
