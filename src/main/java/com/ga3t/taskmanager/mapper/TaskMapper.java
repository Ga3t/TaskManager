package com.ga3t.taskmanager.mapper;


import com.ga3t.taskmanager.dto.TaskDto;
import com.ga3t.taskmanager.entity.TaskEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskMapper {

    public TaskDto toDto(TaskEntity entity){
        return new TaskDto(
                entity.getId(),
                entity.getTitle(),
                entity.getStatus(),
                entity.getPriority(),
                entity.getDescription());
    }

    public TaskEntity toEntity(TaskDto taskDto){
        TaskEntity taskEntity= new TaskEntity();
        taskEntity.setTitle(taskDto.title());
        taskEntity.setDescription(taskDto.description());
        taskEntity.setStatus(taskDto.status());
        taskEntity.setPriority(taskDto.priority());


        return taskEntity;
    }

    public List<TaskDto> toDtoList(List<TaskEntity> entities){
        return entities.stream()
                .map(this::toDto)
                .toList();
    }
}
