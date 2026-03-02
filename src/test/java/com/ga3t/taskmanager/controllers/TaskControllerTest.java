package com.ga3t.taskmanager.controllers;

import com.ga3t.taskmanager.dto.TaskDto;
import com.ga3t.taskmanager.dto.TaskResponseDto;
import com.ga3t.taskmanager.entity.Priority;
import com.ga3t.taskmanager.entity.Status;
import com.ga3t.taskmanager.exception.TaskNotFoundException;
import com.ga3t.taskmanager.security.JwtAuthenticationFilter;
import com.ga3t.taskmanager.security.SecurityUtils;
import com.ga3t.taskmanager.services.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TaskController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class))
@AutoConfigureMockMvc(addFilters = false)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private SecurityUtils securityUtils;

    private TaskDto taskDto;
    private TaskResponseDto taskResponseDto;

    @BeforeEach
    void setUp() {
        taskDto = new TaskDto(
                1L,
                "Test Task",
                Status.TODO,
                Priority.HIGH,
                "Test Description"
        );

        taskResponseDto = new TaskResponseDto(
                List.of(taskDto),
                0,
                10,
                1,
                1L,
                true
        );

        when(securityUtils.getCurrentUserId()).thenReturn(1L);
    }

    private String taskJson(String title, String description, String status, String priority) {
        return String.format(
                "{\"title\":\"%s\",\"description\":\"%s\",\"status\":\"%s\",\"priority\":\"%s\"}",
                title, description, status, priority
        );
    }

    @Test
    @DisplayName("GET /tasks - returns task list")
    void getAllTasks_ReturnsTaskList() throws Exception {
        when(taskService.getTasksWithFilters(anyLong(), any(), any(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(taskResponseDto);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.tasks[0].title").value("Test Task"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(taskService).getTasksWithFilters(eq(1L), any(), any(), eq(0), eq(10), anyString(), anyString());
    }

    @Test
    @DisplayName("GET /tasks - with pagination")
    void getAllTasks_WithPagination_ReturnsPagedResult() throws Exception {
        when(taskService.getTasksWithFilters(anyLong(), any(), any(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(taskResponseDto);

        mockMvc.perform(get("/tasks")
                        .param("pageNo", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk());

        verify(taskService).getTasksWithFilters(eq(1L), any(), any(), eq(1), eq(5), anyString(), anyString());
    }

    @Test
    @DisplayName("GET /tasks - with status filter")
    void getAllTasks_WithStatusFilter_ReturnsFilteredResult() throws Exception {
        when(taskService.getTasksWithFilters(anyLong(), any(), any(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(taskResponseDto);

        mockMvc.perform(get("/tasks")
                        .param("status", "TODO"))
                .andExpect(status().isOk());

        verify(taskService).getTasksWithFilters(eq(1L), eq(Status.TODO), any(), anyInt(), anyInt(), anyString(), anyString());
    }

    @Test
    @DisplayName("GET /tasks/{id} - returns task")
    void getTaskById_WhenExists_ReturnsTask() throws Exception {
        when(taskService.getTaskById(1L, 1L)).thenReturn(taskDto);

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("TODO"));

        verify(taskService).getTaskById(1L, 1L);
    }

    @Test
    @DisplayName("GET /tasks/{id} - not found")
    void getTaskById_WhenNotExists_ReturnsNotFound() throws Exception {
        when(taskService.getTaskById(1L, 99L))
                .thenThrow(new TaskNotFoundException("Task not found: 99"));

        mockMvc.perform(get("/tasks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /tasks - creates task")
    void createTask_WhenValid_ReturnsCreated() throws Exception {
        when(taskService.createTask(anyLong(), any(TaskDto.class))).thenReturn(taskDto);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Test Task", "Description", "TODO", "HIGH")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Task"));

        verify(taskService).createTask(eq(1L), any(TaskDto.class));
    }

    @Test
    @DisplayName("POST /tasks - validation error (blank title)")
    void createTask_WhenBlankTitle_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("", "Description", "TODO", "HIGH")))
                .andExpect(status().isBadRequest());

        verify(taskService, never()).createTask(anyLong(), any());
    }

    @Test
    @DisplayName("POST /tasks - validation error (null status)")
    void createTask_WhenNullStatus_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Test\",\"description\":\"Desc\",\"priority\":\"HIGH\"}"))
                .andExpect(status().isBadRequest());

        verify(taskService, never()).createTask(anyLong(), any());
    }

    @Test
    @DisplayName("PUT /tasks/{id} - updates task")
    void updateTask_WhenExists_ReturnsUpdated() throws Exception {
        TaskDto updatedDto = new TaskDto(
                1L,
                "Updated Task",
                Status.IN_PROGRESS,
                Priority.MEDIUM,
                "Updated Description"
        );

        when(taskService.updateTask(eq(1L), eq(1L), any(TaskDto.class))).thenReturn(updatedDto);

        mockMvc.perform(put("/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Updated Task", "Updated Description", "IN_PROGRESS", "MEDIUM")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        verify(taskService).updateTask(eq(1L), eq(1L), any(TaskDto.class));
    }

    @Test
    @DisplayName("PUT /tasks/{id} - not found")
    void updateTask_WhenNotExists_ReturnsNotFound() throws Exception {
        when(taskService.updateTask(eq(1L), eq(99L), any(TaskDto.class)))
                .thenThrow(new TaskNotFoundException("Task not found: 99"));

        mockMvc.perform(put("/tasks/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Updated", "Description", "TODO", "HIGH")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /tasks/{id} - deletes task")
    void deleteTask_WhenExists_ReturnsNoContent() throws Exception {
        doNothing().when(taskService).deleteTask(1L, 1L);

        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1L, 1L);
    }

    @Test
    @DisplayName("DELETE /tasks/{id} - not found")
    void deleteTask_WhenNotExists_ReturnsNotFound() throws Exception {
        doThrow(new TaskNotFoundException("Task not found: 99"))
                .when(taskService).deleteTask(1L, 99L);

        mockMvc.perform(delete("/tasks/99"))
                .andExpect(status().isNotFound());
    }
}