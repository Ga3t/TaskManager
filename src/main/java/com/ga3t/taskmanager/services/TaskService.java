package com.ga3t.taskmanager.services;

import com.ga3t.taskmanager.dto.TaskDto;
import com.ga3t.taskmanager.dto.TaskResponseDto;
import com.ga3t.taskmanager.entity.Priority;
import com.ga3t.taskmanager.entity.Status;
import com.ga3t.taskmanager.entity.TaskEntity;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface TaskService {

    TaskResponseDto showTaskPage (Long userId, int pageSize, int pageNo, String sortBy, String sortDir);
    TaskDto getTaskById(Long userId, Long taskId);
    TaskDto createTask(Long userId, TaskDto taskDto);
    TaskDto updateTask(Long userId, Long taskId, TaskDto taskDto);
    void deleteTask(Long userId, Long taskId);

    TaskResponseDto getTasksWithFilters(
            Long userId,
            Status status,
            Priority priority,
            int pageNo,
            int pageSize,
            String sortBy,
            String sortDir
    );

}
