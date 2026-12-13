package com.example._5taskmanageremail.repository;

import com.example._5taskmanageremail.model.Task;
import com.example._5taskmanageremail.model.TaskPriority;
import com.example._5taskmanageremail.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Used by the midnight job: past due and not already DONE or OVERDUE.
    // Derived query, so no enum string literals in JPQL.
    List<Task> findByDueDateBeforeAndStatusNotIn(LocalDate date, Collection<TaskStatus> statuses);

    // Used by the 8 AM job: tasks already marked OVERDUE that have not been reminded yet.
    List<Task> findByStatusAndReminderSentFalse(TaskStatus status);

    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    Page<Task> findByPriority(TaskPriority priority, Pageable pageable);

    // status and priority may be null (means "no filter").
    // search must never be null: the service passes "" when there is no search text.
    // That avoids the PostgreSQL error "function lower(bytea) does not exist".
    @Query("""
        SELECT t FROM Task t
        WHERE (:status   IS NULL OR t.status   = :status)
          AND (:priority IS NULL OR t.priority = :priority)
          AND LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
    """)
    Page<Task> filterTasks(
            @Param("status")   TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("search")   String search,
            Pageable pageable
    );

    List<Task> findByDueDateAndStatusNot(LocalDate date, TaskStatus status);
}

//@Repository
//public interface TaskRepository extends JpaRepository<Task, Long> {
//
//    // ── For the scheduler: find tasks that are now overdue ─
//    @Query("SELECT t FROM Task t WHERE t.dueDate < :today AND t.status NOT IN ('DONE','OVERDUE')")
//    List<Task> findOverdueTasks(@Param("today") LocalDate today);
//
//    // ── For the reminder scheduler: find overdue tasks where reminder not sent ─
//    @Query("SELECT t FROM Task t WHERE t.dueDate < :today AND t.status NOT IN ('DONE','OVERDUE') AND t.reminderSent = false")
//    List<Task> findTasksNeedingReminder(@Param("today") LocalDate today);
//
//    // ── Filter by status ───────────────────────────────
//    Page<Task> findByStatus(TaskStatus status, Pageable pageable);
//
//    // ── Filter by priority ─────────────────────────────
//    Page<Task> findByPriority(TaskPriority priority, Pageable pageable);
//
//    // ── Combined flexible query ────────────────────────
//    @Query("""
//        SELECT t FROM Task t
//        WHERE (:status   IS NULL OR t.status   = :status)
//          AND (:priority IS NULL OR t.priority = :priority)
//          AND (:search   IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%',:search,'%')))
//    """)
//    Page<Task> filterTasks(
//            @Param("status")   TaskStatus   status,
//            @Param("priority") TaskPriority priority,
//            @Param("search")   String       search,
//            Pageable pageable
//    );
//
//    // ── Tasks due today ────────────────────────────────
//    List<Task> findByDueDateAndStatusNot(LocalDate date, TaskStatus status);
//}