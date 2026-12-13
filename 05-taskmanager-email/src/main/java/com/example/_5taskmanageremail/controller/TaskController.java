package com.example._5taskmanageremail.controller;

import com.example._5taskmanageremail.dto.TaskRequest;
import com.example._5taskmanageremail.dto.TaskResponse;
import com.example._5taskmanageremail.model.TaskPriority;
import com.example._5taskmanageremail.model.TaskStatus;
import com.example._5taskmanageremail.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    public TaskController(TaskService ts) { taskService = ts; }

    // GET /api/tasks?status=TODO&priority=HIGH&search=fix&page=0&size=10
    @GetMapping
    public ResponseEntity<Map<String, Object>> getTasks(
            @RequestParam(required = false)           TaskStatus   status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false)           String       search,
            @RequestParam(defaultValue = "0")         int          page,
            @RequestParam(defaultValue = "10")        int          size,
            @RequestParam(defaultValue = "createdAt") String       sortBy,
            @RequestParam(defaultValue = "desc")      String       sortDir) {
        return ResponseEntity.ok(
                taskService.getAllTasks(status, priority, search, page, size, sortBy, sortDir));
    }

    // GET /api/tasks/1
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    // POST /api/tasks
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest req) {
        return new ResponseEntity<>(taskService.createTask(req), HttpStatus.CREATED);
    }

    // PUT /api/tasks/1
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest req) {
        return ResponseEntity.ok(taskService.updateTask(id, req));
    }

    // PATCH /api/tasks/1/status?status=DONE
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam TaskStatus status) {
        return ResponseEntity.ok(taskService.updateStatus(id, status));
    }

    // DELETE /api/tasks/1
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok("Task deleted successfully");
    }
}