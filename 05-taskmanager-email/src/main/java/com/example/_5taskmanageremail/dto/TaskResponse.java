package com.example._5taskmanageremail.dto;

import com.example._5taskmanageremail.model.TaskPriority;
import com.example._5taskmanageremail.model.TaskStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaskResponse {
    private Long          id;
    private String        title;
    private String        description;
    private String        assigneeEmail;
    private LocalDate dueDate;
    private TaskStatus status;
    private TaskPriority priority;
    private Boolean       reminderSent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TaskResponse() {}

}