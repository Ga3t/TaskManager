package com.ga3t.taskmanager.controllers;

import com.ga3t.taskmanager.repository.TaskRepository;
import com.ga3t.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        taskRepository.deleteAll();
        userRepository.deleteAll();

        // Register and get token
        MvcResult result = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"testuser\",\"email\":\"test@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        token = extractToken(result.getResponse().getContentAsString());
    }

    private String extractToken(String json) {
        int start = json.indexOf("\"token\":\"") + 9;
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    private Long extractId(String json) {
        int start = json.indexOf("\"id\":") + 5;
        int end = json.indexOf(",", start);
        if (end == -1) {
            end = json.indexOf("}", start);
        }
        return Long.parseLong(json.substring(start, end).trim());
    }

    private String taskJson(String title, String description, String status, String priority) {
        return String.format(
                "{\"title\":\"%s\",\"description\":\"%s\",\"status\":\"%s\",\"priority\":\"%s\"}",
                title, description, status, priority
        );
    }

    @Test
    @DisplayName("POST /tasks - create task")
    void createTask_WhenAuthenticated_ReturnsCreatedTask() throws Exception {
        mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Test Task", "Description", "TODO", "HIGH")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @DisplayName("POST /tasks - without token returns 403")
    void createTask_WhenNotAuthenticated_ReturnsForbidden() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Test Task", "Description", "TODO", "HIGH")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /tasks - validation error")
    void createTask_WhenInvalidData_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"status\":\"TODO\",\"priority\":\"HIGH\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /tasks - returns user tasks")
    void getTasks_WhenAuthenticated_ReturnsTaskList() throws Exception {
        // Create task first
        mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Test Task", "Description", "TODO", "HIGH")))
                .andExpect(status().isCreated());

        // Get tasks
        mockMvc.perform(get("/tasks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.tasks[0].title").value("Test Task"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /tasks - without token returns 403")
    void getTasks_WhenNotAuthenticated_ReturnsForbidden() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /tasks/{id} - returns task")
    void getTaskById_WhenExists_ReturnsTask() throws Exception {
        // Create task
        MvcResult createResult = mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Test Task", "Description", "TODO", "HIGH")))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = extractId(createResult.getResponse().getContentAsString());

        // Get by ID
        mockMvc.perform(get("/tasks/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    @DisplayName("GET /tasks/{id} - not found")
    void getTaskById_WhenNotExists_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/tasks/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /tasks/{id} - updates task")
    void updateTask_WhenExists_ReturnsUpdatedTask() throws Exception {
        // Create task
        MvcResult createResult = mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Original", "Description", "TODO", "LOW")))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = extractId(createResult.getResponse().getContentAsString());

        // Update
        mockMvc.perform(put("/tasks/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Updated", "New Description", "IN_PROGRESS", "HIGH")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.description").value("New Description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    @DisplayName("PUT /tasks/{id} - not found")
    void updateTask_WhenNotExists_ReturnsNotFound() throws Exception {
        mockMvc.perform(put("/tasks/99999")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Updated", "Description", "TODO", "HIGH")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /tasks/{id} - deletes task")
    void deleteTask_WhenExists_ReturnsNoContent() throws Exception {
        // Create task
        MvcResult createResult = mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Task to Delete", "Description", "TODO", "LOW")))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = extractId(createResult.getResponse().getContentAsString());

        // Delete
        mockMvc.perform(delete("/tasks/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // Verify deleted
        mockMvc.perform(get("/tasks/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /tasks/{id} - not found")
    void deleteTask_WhenNotExists_ReturnsNotFound() throws Exception {
        mockMvc.perform(delete("/tasks/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /tasks - with pagination")
    void getTasks_WithPagination_ReturnsPagedResult() throws Exception {
        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post("/tasks")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(taskJson("Task " + i, "Description", "TODO", "HIGH")))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("pageNo", "0")
                        .param("pageSize", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    @DisplayName("GET /tasks - with filter by status")
    void getTasks_WithStatusFilter_ReturnsFilteredResult() throws Exception {
        // Create tasks with different statuses
        mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Todo Task", "Description", "TODO", "HIGH")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Done Task", "Description", "DONE", "LOW")))
                .andExpect(status().isCreated());

        // Filter by TODO
        mockMvc.perform(get("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks.length()").value(1))
                .andExpect(jsonPath("$.tasks[0].title").value("Todo Task"));
    }
}