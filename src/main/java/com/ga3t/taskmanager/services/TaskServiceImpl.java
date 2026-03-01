package com.ga3t.taskmanager.services;


import com.ga3t.taskmanager.dto.TaskDto;
import com.ga3t.taskmanager.dto.TaskResponseDto;
import com.ga3t.taskmanager.entity.TaskEntity;
import com.ga3t.taskmanager.entity.UserEntity;
import com.ga3t.taskmanager.exception.TasksNotFoundException;
import com.ga3t.taskmanager.exception.UserNotFoundException;
import com.ga3t.taskmanager.mapper.TaskMapper;
import com.ga3t.taskmanager.repository.TaskRepository;
import com.ga3t.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService{

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserRepository userRepository;

    @Override
    public TaskResponseDto showTaskPage(Long userId, int pageSize, int pageNo) {


        Pageable pageable = PageRequest.of(pageNo, pageSize);
        Page<TaskEntity> tasksPage =  taskRepository.findByUserId(userId, pageable);

        List<TaskDto> tasks = taskMapper.toDtoList(tasksPage.getContent());

        return new TaskResponseDto(tasks,
                tasksPage.getNumber(),
                tasksPage.getSize(),
                tasksPage.getTotalPages(),
                tasksPage.getTotalElements(),
                tasksPage.isLast());
    }

    @Override
    public TaskDto getTaskById(Long userId, Long taskId) {

        TaskEntity task = taskRepository.findByIdAndUserId(taskId,userId).orElseThrow(
                ()-> new TasksNotFoundException("Task not found: "+taskId));

        return taskMapper.toDto(task);
    }

    @Override
    public TaskDto createTask(Long userId, TaskDto taskDto) {

        TaskEntity task= taskMapper.toEntity(taskDto);
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(()-> new UserNotFoundException(""));
        task.setUser(user);

        taskRepository.save(task);

        return taskMapper.toDto(task);
    }

    @Override
    public TaskDto updateTask(Long userId, TaskDto taskDto) {

        TaskEntity task = taskRepository.findByIdAndUserId(taskDto.id(), userId)
                .orElseThrow(()-> new TasksNotFoundException("Task not found: "+ taskDto.id()));

        task.setTitle(taskDto.title());
        task.setDescription(taskDto.description());
        task.setStatus(taskDto.status());
        task.setPriority(taskDto.priority());

        TaskEntity updatedTask = taskRepository.save(task);

        return taskMapper.toDto(updatedTask);
    }

    @Override
    public void deleteTask(Long userId, Long taskId) {

        TaskEntity task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(()-> new TasksNotFoundException("Task not found: "+taskId));

        taskRepository.delete(task);
    }
}
