package com.ga3t.taskmanager.dto;

import java.util.List;

public record TaskResponseDto(List<TaskDto> tasks,
                              int pageSize,
                              int pageNo,
                              int totalPages,
                              long totalElements,
                              boolean isLast) {
}
