package com.example._5taskmanageremail.model;

public enum TaskStatus {
    TODO,        // not started
    IN_PROGRESS, // currently being worked on
    DONE,        // completed
    OVERDUE      // past due date and not done — set by the scheduler
}