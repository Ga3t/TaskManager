package com.ga3t.taskmanager.controllers;

import com.ga3t.taskmanager.dto.TaskDto;
import com.ga3t.taskmanager.dto.TaskResponseDto;
import com.ga3t.taskmanager.entity.Priority;
import com.ga3t.taskmanager.entity.Status;
import com.ga3t.taskmanager.security.SecurityUtils;
import com.ga3t.taskmanager.services.TaskService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController{

    private final TaskService taskService;
    private final SecurityUtils securityUtils;

    @GetMapping
    public ResponseEntity<TaskResponseDto> showAllTask(@RequestParam(required = false) Status status,
                                                       @RequestParam(required = false) Priority priority,
                                                       @RequestParam(required = false) String title,
                                                       @RequestParam(name="pageSize", defaultValue = "10")@Min(1) @Max(100) int pageSize,
                                                       @RequestParam(name="pageNo", defaultValue = "0")@Min(0) int pageNo,
                                                       @RequestParam(defaultValue = "createAt") String sortBy,
                                                       @RequestParam(defaultValue = "desc") @Pattern(regexp = "asc|desc") String sortDir){

        List<String> allowedSortFields = List.of("createAt", "updateAt", "title", "priority", "status");
        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field: " + sortBy);
        }

        Long userId = securityUtils.getCurrentUserId();
        TaskResponseDto responseDto = taskService.getTasksWithFilters(userId, status, priority, pageNo, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskDto> showTask(@PathVariable Long taskId){

        Long userId = securityUtils.getCurrentUserId();

        TaskDto response = taskService.getTaskById(userId, taskId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody TaskDto taskDto){
        Long userId= securityUtils.getCurrentUserId();

        TaskDto response = taskService.createTask(userId, taskDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<String> deleteTask(@PathVariable Long taskId){

        Long userId= securityUtils.getCurrentUserId();
        taskService.deleteTask(userId, taskId);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long taskId,
                                              @Valid @RequestBody TaskDto updatedTaskDto){

        Long userId = securityUtils.getCurrentUserId();
        TaskDto taskDto = taskService.updateTask(userId, taskId, updatedTaskDto);

        return ResponseEntity.ok(taskDto);
    }


}
