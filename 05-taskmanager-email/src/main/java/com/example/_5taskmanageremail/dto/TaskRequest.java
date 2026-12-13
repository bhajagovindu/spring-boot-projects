package com.example._5taskmanageremail.dto;

import com.example._5taskmanageremail.model.TaskPriority;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200, message = "Title must be 3–200 characters")
    private String title;

    private String description;

    @NotBlank(message = "Assignee email is required")
    @Email(message = "Must be a valid email address")
    private String assigneeEmail;

    @NotNull(message = "Due date is required")
    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;

    private TaskPriority priority = TaskPriority.MEDIUM;

}