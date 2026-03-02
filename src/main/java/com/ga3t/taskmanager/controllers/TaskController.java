package com.ga3t.taskmanager.controllers;

import com.ga3t.taskmanager.dto.TaskDto;
import com.ga3t.taskmanager.dto.TaskResponseDto;
import com.ga3t.taskmanager.security.SecurityUtils;
import com.ga3t.taskmanager.services.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController{

    private final TaskService taskService;
    private final SecurityUtils securityUtils;

    @GetMapping
    public ResponseEntity<TaskResponseDto> showAllTask(@RequestParam(name="pageSize", defaultValue = "10") int pageSize,
                                                       @RequestParam(name="pageNo", defaultValue = "0") int pageNo){
        Long userId = securityUtils.getCurrentUserId();
        TaskResponseDto responseDto = taskService.showTaskPage(userId,pageSize, pageNo);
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
        TaskDto taskDto = taskService.updateTask(userId, updatedTaskDto);

        return ResponseEntity.ok(taskDto);
    }


}
