package com.Ansh.taskmanager.Repository;

import com.Ansh.taskmanager.model.Task;
import com.Ansh.taskmanager.model.TaskPriority;
import com.Ansh.taskmanager.model.TaskStatus;
import org.springframework.cglib.core.Local;
import org.springframework.data.jpa.repository.JpaRepository;
import org.yaml.snakeyaml.events.Event;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(TaskStatus status);

    List<Task> findByPriority(TaskPriority priority);

    List<Task> findByTitleContainingIgnoreCase(String keyword);

    List<Task> findByStatusAndPriority(TaskStatus status, TaskPriority priority);

    List<Task> findAllByOrderByDueDateAsc();

    List<Task> findByDueDateBeforeAndStatusNot(LocalDate dueDate, TaskStatus status);

    List<Task> findByDueDate(LocalDate dueDate);

    List<Task> findByDueDateBetween(LocalDate startDate, LocalDate endDate);

    void deleteAllById(Iterable<? extends Long> ids);

    Long countByStatus(TaskStatus status);

    List<Task> findByDueDateLessThanAndStatusNot(LocalDate today, TaskStatus completed);

    List<Task> findByDueDateGreaterThanAndDueDateLessThanAndStatusNot
            (LocalDate today, LocalDate nextWeek, TaskStatus completed);

    List<Task> findByDueDateAndStatusNot(LocalDate today, TaskStatus completed);

}
