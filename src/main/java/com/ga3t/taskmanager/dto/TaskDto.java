package com.ga3t.taskmanager.dto;

import com.ga3t.taskmanager.entity.Priority;
import com.ga3t.taskmanager.entity.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TaskDto(Long id,

                      @NotBlank(message = "Title is required")
                      @Size(min = 1, max = 100, message = "Title must be between 3 and 100 characters")
                      String title,

                      @NotNull(message = "Status is required")
                      Status status,

                      @NotNull(message = "Priority is required")
                      Priority priority,

                      @Size(max = 500, message = "Description must not exceed 500 characters")
                      String description){
}
