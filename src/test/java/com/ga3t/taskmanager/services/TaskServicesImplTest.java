package com.ga3t.taskmanager.services;

import com.ga3t.taskmanager.dto.TaskDto;
import com.ga3t.taskmanager.dto.TaskResponseDto;
import com.ga3t.taskmanager.entity.Priority;
import com.ga3t.taskmanager.entity.Status;
import com.ga3t.taskmanager.entity.TaskEntity;
import com.ga3t.taskmanager.entity.UserEntity;
import com.ga3t.taskmanager.exception.TaskNotFoundException;
import com.ga3t.taskmanager.exception.UserNotFoundException;
import com.ga3t.taskmanager.mapper.TaskMapper;
import com.ga3t.taskmanager.repository.TaskRepository;
import com.ga3t.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceImpl taskService;

    private UserEntity user;
    private TaskEntity task;
    private TaskDto taskDto;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        task = new TaskEntity();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setDescription("Test Description");
        task.setStatus(Status.TODO);
        task.setPriority(Priority.HIGH);
        task.setCreateAt(LocalDateTime.now());
        task.setUser(user);

        taskDto = new TaskDto(
                1L,
                "Test Task",
                Status.TODO,
                Priority.HIGH,
                "Test Description"

        );
    }

    @Test
    @DisplayName("getTaskById - success")
    void getTaskById_WhenTaskExists_ReturnsTaskDto() {
        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(task));
        when(taskMapper.toDto(task)).thenReturn(taskDto);

        TaskDto result = taskService.getTaskById(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(result.title()).isEqualTo("Test Task");
        verify(taskRepository).findByIdAndUserId(1L, 1L);
    }

    @Test
    @DisplayName("getTaskById - task not found")
    void getTaskById_WhenTaskNotExists_ThrowsException() {
        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(1L, 1L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("Task not found");
    }

    @Test
    @DisplayName("createTask - success")
    void createTask_WhenUserExists_ReturnsCreatedTask() {

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskMapper.toEntity(taskDto)).thenReturn(task);
        when(taskRepository.save(any(TaskEntity.class))).thenReturn(task);
        when(taskMapper.toDto(task)).thenReturn(taskDto);

        TaskDto result = taskService.createTask(1L, taskDto);


        assertThat(result).isNotNull();
        assertThat(result.title()).isEqualTo("Test Task");
        verify(taskRepository).save(any(TaskEntity.class));
    }

    @Test
    @DisplayName("createTask - user not found")
    void createTask_WhenUserNotExists_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(1L, taskDto))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("updateTask - success")
    void updateTask_WhenTaskExists_ReturnsUpdatedTask() {
        TaskDto updatedDto = new TaskDto(
                1L,
                "Updated Title",
                Status.IN_PROGRESS,
                Priority.MEDIUM,
                "Updated Description"
        );

        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(TaskEntity.class))).thenReturn(task);
        when(taskMapper.toDto(any(TaskEntity.class))).thenReturn(updatedDto);

        TaskDto result = taskService.updateTask(1L, 1L,updatedDto);

        assertThat(result.title()).isEqualTo("Updated Title");
        assertThat(result.status()).isEqualTo(Status.IN_PROGRESS);
        verify(taskRepository).save(any(TaskEntity.class));
    }

    @Test
    @DisplayName("updateTask - task not found")
    void updateTask_WhenTaskNotExists_ThrowsException() {

        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(1L,1L, taskDto))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    @DisplayName("deleteTask - success")
    void deleteTask_WhenTaskExists_DeletesTask() {

        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(task));
        doNothing().when(taskRepository).delete(task);

        taskService.deleteTask(1L, 1L);
        verify(taskRepository).delete(task);
    }

    @Test
    @DisplayName("deleteTask - task not found")
    void deleteTask_WhenTaskNotExists_ThrowsException() {
        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.deleteTask(1L, 1L))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    @DisplayName("getTasksByUser - returns paginated tasks")
    void getTasksByUser_ReturnsPagedResult() {

        List<TaskEntity> tasks = List.of(task);
        Page<TaskEntity> page = new PageImpl<>(tasks);

        when(taskRepository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(page);
        when(taskMapper.toDtoList(tasks)).thenReturn(List.of(taskDto));


        TaskResponseDto result = taskService.showTaskPage(1L, 10, 0, "createdAt", "desc");
        assertThat(result).isNotNull();
        assertThat(result.tasks()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1);
    }
}