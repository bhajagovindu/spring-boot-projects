task-manager/src/main/java/com/example/taskmanager/
  model/
    Task.java ← entity: title, description, dueDate, status, priority
    TaskStatus.java ← enum: TODO, IN_PROGRESS, DONE, OVERDUE
    TaskPriority.java ← enum: LOW, MEDIUM, HIGH, CRITICAL
  dto/
    TaskRequest.java ← create/update request with validation
    TaskResponse.java ← response shape sent to client
  exception/
    ResourceNotFoundException.java
    ErrorResponse.java
    GlobalExceptionHandler.java
  repository/
    TaskRepository.java ← custom queries for filtering + overdue tasks
  service/
    TaskService.java ← business logic with @Cacheable
    EmailService.java ← sends HTML reminder emails
    TaskScheduler.java ← @Scheduled jobs: check overdue, send reminders
  controller/
    TaskController.java ← REST endpoints
  config/
    CacheConfig.java ← cache configuration
  TaskManagerApplication.java ← main class with @EnableScheduling @EnableCaching