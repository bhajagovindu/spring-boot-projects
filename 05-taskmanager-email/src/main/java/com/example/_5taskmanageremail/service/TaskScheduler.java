package com.example._5taskmanageremail.service;

import com.example._5taskmanageremail.model.Task;
import com.example._5taskmanageremail.model.TaskStatus;
import com.example._5taskmanageremail.repository.TaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class TaskScheduler {

    private final TaskRepository taskRepository;
    private final EmailService emailService;

    public TaskScheduler(TaskRepository taskRepository, EmailService emailService) {
        this.taskRepository = taskRepository;
        this.emailService = emailService;
    }

    // Job 1: at midnight, mark every past-due task that is not DONE as OVERDUE.
    // zone = ... makes the time independent of the server's own timezone.
    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Kolkata")
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "task", allEntries = true)
    })
    public void markOverdueTasks() {
        List<Task> overdue = taskRepository.findByDueDateBeforeAndStatusNotIn(
                LocalDate.now(), List.of(TaskStatus.DONE, TaskStatus.OVERDUE));

        overdue.forEach(t -> t.setStatus(TaskStatus.OVERDUE));
        taskRepository.saveAll(overdue);

        if (!overdue.isEmpty()) {
            System.out.println("Marked " + overdue.size() + " tasks as OVERDUE");
        }
    }

    // Job 2: at 8 AM, remind about tasks that are OVERDUE and not yet reminded.
    // FIX 5: the old query excluded OVERDUE tasks, but Job 1 turns every late task
    // into OVERDUE first, so this job found nothing and no reminder was ever sent.
    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Kolkata")
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "task", allEntries = true)
    })
    public void sendOverdueReminders() {
        List<Task> tasks = taskRepository.findByStatusAndReminderSentFalse(TaskStatus.OVERDUE);

        int sent = 0;
        for (Task task : tasks) {
            // Only mark as reminded if the email really went out, so a failed send is retried tomorrow.
            if (emailService.sendOverdueReminder(task)) {
                task.setReminderSent(true);
                sent++;
            }
        }
        taskRepository.saveAll(tasks);

        System.out.println("Sent " + sent + " of " + tasks.size() + " overdue reminders");
    }

    // Job 3: demo job, every 60 seconds.
    @Scheduled(fixedRate = 60000)
    public void logTaskStats() {
        System.out.println("Total tasks in DB: " + taskRepository.count());
    }
}

//@Component
//public class TaskScheduler {
//
//    private final TaskRepository taskRepository;
//    private final EmailService    emailService;
//
//    public TaskScheduler(TaskRepository tr, EmailService es) {
//        taskRepository = tr; emailService = es;
//    }
//
//    // ── Job 1: Mark tasks as OVERDUE every day at midnight ─
//    // cron = "second minute hour day month weekday"
//    @Scheduled(cron = "0 0 0 * * *")       // runs at 00:00:00 every day
//    @Transactional
//    @CacheEvict(value = "tasks", allEntries = true) // clear cache after bulk update
//    public void markOverdueTasks() {
//        List<Task> overdueTasks = taskRepository.findOverdueTasks(LocalDate.now());
//
//        for (Task task : overdueTasks) {
//            task.setStatus(TaskStatus.OVERDUE);
//            taskRepository.save(task);
//        }
//
//        if (!overdueTasks.isEmpty()) {
//            System.out.println("⏰ Marked " + overdueTasks.size() + " tasks as OVERDUE");
//        }
//    }
//
//    // ── Job 2: Send email reminders every day at 8AM ──
//    @Scheduled(cron = "0 0 8 * * *")        // runs at 08:00:00 every day
//    @Transactional
//    public void sendOverdueReminders() {
//        List<Task> tasks = taskRepository.findTasksNeedingReminder(LocalDate.now());
//
//        for (Task task : tasks) {
//            emailService.sendOverdueReminder(task);
//            task.setReminderSent(true);   // prevent duplicate reminders
//            taskRepository.save(task);
//        }
//
//        System.out.println("📧 Sent " + tasks.size() + " overdue reminders");
//    }
//
//    // ── Job 3: Every minute check + log task stats (demo) ─
//    // Change to a longer interval in production
//    @Scheduled(fixedRate = 60000)             // every 60 seconds
//    public void logTaskStats() {
//        long total = taskRepository.count();
//        System.out.println("📊 Total tasks in DB: " + total);
//    }
//}
