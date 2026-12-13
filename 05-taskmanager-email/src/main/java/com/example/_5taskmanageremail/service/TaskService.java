package com.example._5taskmanageremail.service;

import com.example._5taskmanageremail.dto.TaskRequest;
import com.example._5taskmanageremail.dto.TaskResponse;
import com.example._5taskmanageremail.exception.ResourceNotFoundException;
import com.example._5taskmanageremail.model.Task;
import com.example._5taskmanageremail.model.TaskPriority;
import com.example._5taskmanageremail.model.TaskStatus;
import com.example._5taskmanageremail.repository.TaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final EmailService emailService;

    public TaskService(TaskRepository taskRepository, EmailService emailService) {
        this.taskRepository = taskRepository;
        this.emailService = emailService;
    }

    // FIX 1: the cache key now contains EVERY parameter that changes the result.
    // Before, ?status=TODO and ?status=DONE shared one cache entry.
    @Cacheable(
            value = "tasks",
            key = "#status + '-' + #priority + '-' + #search + '-' + #page + '-' + #size + '-' + #sortBy + '-' + #sortDir"
    )
    public Map<String, Object> getAllTasks(
            TaskStatus status, TaskPriority priority, String search,
            int page, int size, String sortBy, String sortDir) {

        // FIX 3: never pass null into LOWER(...) on PostgreSQL. Empty string matches every title.
        String searchText = (search == null) ? "" : search.trim();

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Task> taskPage = taskRepository.filterTasks(status, priority, searchText, pageable);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("content", taskPage.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
        res.put("pageNo", taskPage.getNumber());
        res.put("pageSize", taskPage.getSize());
        res.put("totalElements", taskPage.getTotalElements());
        res.put("totalPages", taskPage.getTotalPages());
        res.put("last", taskPage.isLast());
        return res;
    }

    @Cacheable(value = "task", key = "#id")
    public TaskResponse getTaskById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskResponse createTask(TaskRequest req) {
        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setAssigneeEmail(req.getAssigneeEmail());
        task.setDueDate(req.getDueDate());
        task.setPriority(req.getPriority());
        Task saved = taskRepository.save(task);

        emailService.sendTaskAssignedEmail(saved);
        return toResponse(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "task", key = "#id")
    })
    public TaskResponse updateTask(Long id, TaskRequest req) {
        Task task = findOrThrow(id);
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setAssigneeEmail(req.getAssigneeEmail());
        task.setDueDate(req.getDueDate());
        task.setPriority(req.getPriority());
        return toResponse(taskRepository.save(task));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "task", key = "#id")
    })
    public TaskResponse updateStatus(Long id, TaskStatus newStatus) {
        Task task = findOrThrow(id);
        task.setStatus(newStatus);
        return toResponse(taskRepository.save(task));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "task", key = "#id")
    })
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task", "id", id);
        }
        taskRepository.deleteById(id);
    }

    private Task findOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
    }

    private TaskResponse toResponse(Task t) {
        TaskResponse r = new TaskResponse();
        r.setId(t.getId());
        r.setTitle(t.getTitle());
        r.setDescription(t.getDescription());
        r.setAssigneeEmail(t.getAssigneeEmail());
        r.setDueDate(t.getDueDate());
        r.setStatus(t.getStatus());
        r.setPriority(t.getPriority());
        r.setReminderSent(t.getReminderSent());
        r.setCreatedAt(t.getCreatedAt());
        r.setUpdatedAt(t.getUpdatedAt());
        return r;
    }
}

//@Service
//public class TaskService {
//
//    private final TaskRepository taskRepository;
//    private final EmailService    emailService;
//
//    public TaskService(TaskRepository tr, EmailService es) {
//        taskRepository = tr; emailService = es;
//    }
//
//    // ── GET all tasks — result cached ─────────────────
//    @Cacheable(value = "tasks", key = "#status + '-' + #priority + '-' + #search + '-' + #page + '-' + #size + '-' + #sortBy + '-' + #sortDir")
//    public Map<String, Object> getAllTasks(
//            TaskStatus status, TaskPriority priority,
//            String search, int page, int size, String sortBy, String sortDir) {
//
//        Sort sort = sortDir.equalsIgnoreCase("asc")
//                ? Sort.by(sortBy).ascending()
//                : Sort.by(sortBy).descending();
//
//        Pageable pageable = PageRequest.of(page, size, sort);
//        Page<Task> taskPage = taskRepository.filterTasks(status, priority, search, pageable);
//
//        Map<String, Object> res = new LinkedHashMap<>();
//        res.put("content", taskPage.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
//        res.put("pageNo",        taskPage.getNumber());
//        res.put("pageSize",      taskPage.getSize());
//        res.put("totalElements", taskPage.getTotalElements());
//        res.put("totalPages",    taskPage.getTotalPages());
//        res.put("last",         taskPage.isLast());
//        return res;
//    }
//
//    // ── GET single task — cached by id ────────────────
//    @Cacheable(value = "task", key = "#id")
//    public TaskResponse getTaskById(Long id) {
//        return toResponse(taskRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id)));
//    }
//
//    // ── CREATE task — evicts list cache ───────────────
//    @Transactional
//    @CacheEvict(value = "tasks", allEntries = true)
//    public TaskResponse createTask(TaskRequest req) {
//        Task task = new Task();
//        task.setTitle(req.getTitle());
//        task.setDescription(req.getDescription());
//        task.setAssigneeEmail(req.getAssigneeEmail());
//        task.setDueDate(req.getDueDate());
//        task.setPriority(req.getPriority());
//        Task saved = taskRepository.save(task);
//
//        // Send assignment email after saving
//        emailService.sendTaskAssignedEmail(saved);
//
//        return toResponse(saved);
//    }
//
//    // ── UPDATE task ───────────────────────────────────
//    @Transactional
//    @Caching(evict = {
//            @CacheEvict(value = "tasks", allEntries = true),
//            @CacheEvict(value = "task",  key = "#id")
//    })
//    public TaskResponse updateTask(Long id, TaskRequest req) {
//        Task task = taskRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
//        task.setTitle(req.getTitle());
//        task.setDescription(req.getDescription());
//        task.setAssigneeEmail(req.getAssigneeEmail());
//        task.setDueDate(req.getDueDate());
//        task.setPriority(req.getPriority());
//        return toResponse(taskRepository.save(task));
//    }
//
//    // ── UPDATE status only (PATCH) ────────────────────
//    @Transactional
//    @Caching(evict = {
//            @CacheEvict(value = "tasks", allEntries = true),
//            @CacheEvict(value = "task",  key = "#id")
//    })
//    public TaskResponse updateStatus(Long id, TaskStatus newStatus) {
//        Task task = taskRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
//        task.setStatus(newStatus);
//        return toResponse(taskRepository.save(task));
//    }
//
//    // ── DELETE task ───────────────────────────────────
//    @Transactional
//    @Caching(evict = {
//            @CacheEvict(value = "tasks", allEntries = true),
//            @CacheEvict(value = "task",  key = "#id")
//    })
//    public void deleteTask(Long id) {
//        if (!taskRepository.existsById(id)) {
//            throw new ResourceNotFoundException("Task", "id", id);
//        }
//        taskRepository.deleteById(id);
//    }
//
//    private TaskResponse toResponse(Task t) {
//        TaskResponse r = new TaskResponse();
//        r.setId(t.getId()); r.setTitle(t.getTitle()); r.setDescription(t.getDescription());
//        r.setAssigneeEmail(t.getAssigneeEmail()); r.setDueDate(t.getDueDate());
//        r.setStatus(t.getStatus()); r.setPriority(t.getPriority());
//        r.setReminderSent(t.getReminderSent()); r.setCreatedAt(t.getCreatedAt());
//        r.setUpdatedAt(t.getUpdatedAt());
//        return r;
//    }
//}