package com.ga3t.taskmanager.dto;

import com.ga3t.taskmanager.entity.Priority;
import com.ga3t.taskmanager.entity.Status;

import java.time.LocalDateTime;

public record TaskDto(Long id,
                      String title,
                      Status status,
                      Priority priority,
                      String description){
}
