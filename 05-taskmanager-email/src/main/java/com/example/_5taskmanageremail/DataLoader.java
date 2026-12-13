package com.example._5taskmanageremail;

import com.example._5taskmanageremail.model.Task;
import com.example._5taskmanageremail.model.TaskPriority;
import com.example._5taskmanageremail.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataLoader implements CommandLineRunner {

    private final TaskRepository repo;
    public DataLoader(TaskRepository r) { repo = r; }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            save("Fix login bug",
                    "Users cannot login with special chars in password",
                    "bhaja@tvscredit.com",
                    LocalDate.now().plusDays(2),
                    TaskPriority.CRITICAL);

            save("Write unit tests for payment module",
                    "Cover all edge cases in PaymentService",
                    "bhaja@tvscredit.com",
                    LocalDate.now().plusDays(5),
                    TaskPriority.HIGH);

            save("Update API documentation",
                    "Add Swagger docs for new endpoints",
                    "dev@example.com",
                    LocalDate.now().plusDays(7),
                    TaskPriority.MEDIUM);

            save("Upgrade Spring Boot version",
                    "Upgrade from 3.1 to 3.2",
                    "lead@example.com",
                    LocalDate.now().plusDays(14),
                    TaskPriority.LOW);

            System.out.println("✅ Sample tasks loaded into PostgreSQL!");
        }
    }

    private void save(String title, String desc, String email,
                      LocalDate due, TaskPriority priority) {
        Task t = new Task();
        t.setTitle(title); t.setDescription(desc);
        t.setAssigneeEmail(email); t.setDueDate(due);
        t.setPriority(priority);
        repo.save(t);
    }
}