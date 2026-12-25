package com.Ansh.taskmanager.controller;

import java.time.LocalDate;
import java.util.List;

import com.Ansh.taskmanager.Service.TaskService;
import com.Ansh.taskmanager.dto.BulkDeleteRequestDTO;
import com.Ansh.taskmanager.dto.TaskRequestDTO;
import com.Ansh.taskmanager.dto.TaskResponseDTO;
import com.Ansh.taskmanager.dto.TaskStatsDTO;
import com.Ansh.taskmanager.model.Task;
import com.Ansh.taskmanager.model.TaskPriority;
import com.Ansh.taskmanager.model.TaskStatus;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    public List<TaskResponseDTO> getAllTasks() {
        return taskService.getAllTasks();
    }

    @PostMapping("/tasks")
    public TaskResponseDTO createTask(@Valid @RequestBody TaskRequestDTO dto) {
        return taskService.createTask(dto);
    }

    @GetMapping("/tasks/{id}")
    public TaskResponseDTO getTask(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @PutMapping("/tasks/{id}")
    public TaskResponseDTO updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequestDTO dto) {
        return taskService.updateTask(id, dto );
    }

    @DeleteMapping("tasks/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    @GetMapping("/tasks/status/{status}")
    public List<TaskResponseDTO> getTaskBystatus(@PathVariable TaskStatus status) {
        return taskService.getTaskByStatus(status);
    }

    @GetMapping("/tasks/priority/{priority}")
    public List<TaskResponseDTO> getTaskByPriority(@PathVariable TaskPriority priority) {
        return taskService.getTaskByPriority(priority);
    }

    @GetMapping("/tasks/search")
    public List<TaskResponseDTO> searchTasks(@RequestParam String keyword) {
        return taskService.searchTaskByTitle(keyword);
    }

    @GetMapping("/tasks/filter")
    public List<TaskResponseDTO> filterTask(@RequestParam TaskStatus status
            , @RequestParam TaskPriority priority) {
        return taskService.getTaskByStatusAndPriority(status, priority);
    }

    @GetMapping("/tasks/sort/due-date")
    public List<TaskResponseDTO> getTaskSortedByDueDate() {
        return taskService.getTaskByDueDate();
    }

    @GetMapping("/tasks/page")
    public Page<TaskResponseDTO> getTaskPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "ASC") String direction) {

        return taskService.getTaskPaginated(page, size, direction);
    }

    @PatchMapping("/tasks/{id}/status")
    public TaskResponseDTO updateTaskStatus(@PathVariable Long id
            , @RequestParam TaskStatus status) {
        return taskService.updateTaskStatus(id, status);
    }

    @GetMapping("/tasks/overdue")
    public List<TaskResponseDTO> getTaskByDueDateAndStatus() {
        return taskService.findOverdueTasks();
    }

    @GetMapping("/tasks/today")
    public List<TaskResponseDTO> findTaskDueToday() {
        return taskService.getTaskDueToday();
    }

    @GetMapping("/tasks/date-range")
    public List<TaskResponseDTO> findTaskBetweenDateRange(@RequestParam LocalDate startDate,
                                                          @RequestParam LocalDate endDate) {
        return taskService.getTaskBetweenDateRange(startDate, endDate);
    }

    @GetMapping("/tasks/sort")
    public List<TaskResponseDTO> getTaskSorted(@RequestParam String field
            , @RequestParam (defaultValue = "ASC") String direction) {
        return taskService.getTaskSorted(field, direction);
    }

    @DeleteMapping("tasks/bulk")
    public ResponseEntity<String> deleteTask(@Valid @RequestBody BulkDeleteRequestDTO request) {
        taskService.deleteTasks(request.getIds());

        return ResponseEntity.ok("Task deleted successfully");
    }

    @GetMapping("/tasks/stats")
    public TaskStatsDTO getTaskStats() {
        return taskService.getTaskStats();
    }

    @GetMapping("/tasks/duetask")
    public List<TaskResponseDTO> getByDueTask() {
        return taskService.getByDueTasks(LocalDate.now(), TaskStatus.COMPLETED);
    }

    @GetMapping("/tasks/duetask/week")
    public List<TaskResponseDTO> getWeeklyDueTask() {
        return taskService.getWeeklyDueTask(LocalDate.now(), LocalDate.now().plusDays(7), TaskStatus.COMPLETED);
    }

    @GetMapping("tasks/duetask/today")
    public List<Task> getTodaysDueTask() {
        return taskService.getTodaysDueTask(LocalDate.now(), TaskStatus.COMPLETED);
    }
}
