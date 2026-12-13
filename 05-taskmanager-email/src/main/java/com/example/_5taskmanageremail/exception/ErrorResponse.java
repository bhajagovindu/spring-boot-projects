package com.example._5taskmanageremail.exception;

import java.time.LocalDateTime;
import java.util.List;

public class ErrorResponse {
    private LocalDateTime timestamp = LocalDateTime.now();
    private int status;
    private String error;
    private String message;
    private List<String> details;

    public ErrorResponse(int s, String e, String m) { status=s; error=e; message=m; }
    public ErrorResponse(int s, String e, String m, List<String> d) { this(s,e,m); details=d; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int           getStatus()    { return status; }
    public String        getError()     { return error; }
    public String        getMessage()   { return message; }
    public List<String>  getDetails()   { return details; }
}