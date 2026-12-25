package com.Ansh.taskmanager.Service;

import com.Ansh.taskmanager.Repository.TaskRepository;
import com.Ansh.taskmanager.dto.TaskRequestDTO;
import com.Ansh.taskmanager.dto.TaskResponseDTO;
import com.Ansh.taskmanager.dto.TaskStatsDTO;
import com.Ansh.taskmanager.model.Task;
import com.Ansh.taskmanager.model.TaskPriority;
import com.Ansh.taskmanager.model.TaskStatus;
import org.hibernate.query.SortDirection;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<TaskResponseDTO> getAllTasks() {
        return taskRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    public Task saveTask(Task task) {
        return taskRepository.save(task);
    }

    public TaskResponseDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found with id: " + id
                ));

        return convertToDTO(task);
    }

    public TaskResponseDTO updateTask(Long id, TaskRequestDTO dto) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException
                        (HttpStatus.NOT_FOUND, "Task is not found with id: "+id));

        existingTask.setTitle(dto.getTitle());
        existingTask.setDescription(dto.getDescription());
        existingTask.setPriority(dto.getPriority());
        existingTask.setDueDate(dto.getDueDate());

        Task updatedTask = taskRepository.save(existingTask);

        return convertToDTO(updatedTask);
    }

    public void deleteTask(Long id) {
        if(!taskRepository.existsById(id)) {
            throw new ResponseStatusException
                    (HttpStatus.NOT_FOUND, "Task is not found with this id: "+id);
        }
        taskRepository.deleteById(id);
    }

    public List<TaskResponseDTO> getTaskByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status).stream().map(this::convertToDTO).toList();
    }

    public List<TaskResponseDTO> getTaskByPriority(TaskPriority priority) {
        return taskRepository.findByPriority(priority).stream().map(this::convertToDTO).toList();
    }

    public List<TaskResponseDTO> searchTaskByTitle(String keyword) {
        return taskRepository.findByTitleContainingIgnoreCase(keyword).stream()
                .map(this::convertToDTO).toList();
    }

    public List<TaskResponseDTO> getTaskByStatusAndPriority(TaskStatus status
            , TaskPriority priority) {
        return taskRepository.findByStatusAndPriority(status, priority).stream()
                .map(this::convertToDTO).toList();
    }

    public List<TaskResponseDTO> getTaskByDueDate() {
        return taskRepository.findAllByOrderByDueDateAsc().stream()
                .map(this::convertToDTO).toList();
    }

    public Page<TaskResponseDTO> getTaskPaginated(int page, int size, String direction) {
        Pageable pageable = PageRequest.of(page, size
                , Sort.by(Sort.Direction.fromString(direction), "dueDate"));
        return taskRepository.findAll(pageable).map(this::convertToDTO);
    }

    public TaskResponseDTO convertToDTO(Task task) {

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());

        return dto;
    }

    public Task convertToEntity(TaskRequestDTO dto) {
        Task task = new Task();

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());

        return task;
    }

    public TaskResponseDTO createTask(TaskRequestDTO dto) {
        Task task = convertToEntity(dto);
        Task savedTask = taskRepository.save(task);

        return convertToDTO(savedTask);
    }

    public TaskResponseDTO updateTaskStatus(Long id, TaskStatus status) {
        Task task = taskRepository.findById(id).orElseThrow
                (()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        task.setStatus(status);
        Task updatedStatus = taskRepository.save(task);

        return convertToDTO(updatedStatus);
    }

    public List<TaskResponseDTO> findOverdueTasks() {
        return taskRepository.findByDueDateBeforeAndStatusNot(LocalDate.now(),
                        TaskStatus.COMPLETED).stream().map(this::convertToDTO).toList();
    }

    public List<TaskResponseDTO> getTaskDueToday() {
        return taskRepository.findByDueDate(LocalDate.now()).stream()
                .map(this::convertToDTO).toList();
    }

    public List<TaskResponseDTO> getTaskBetweenDateRange(LocalDate startDate, LocalDate endDate) {
        return taskRepository.findByDueDateBetween(startDate, endDate).stream()
                .map(this::convertToDTO).toList();
    }

    public List<TaskResponseDTO> getTaskSorted(String field, String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), field);

        return taskRepository.findAll(sort).stream().map(this::convertToDTO).toList();
    }

    public void deleteTasks(List<Long> ids) {
        taskRepository.deleteAllById(ids);
    }

    public TaskStatsDTO getTaskStats() {
        long totalTasks = taskRepository.count();
        long pendingTasks = taskRepository.countByStatus(TaskStatus.PENDING);
        long inProgressTasks = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);
        long completedTasks = taskRepository.countByStatus(TaskStatus.COMPLETED);

        double completionPercentage = totalTasks == 0
                ? 0.0
                : (completedTasks * 100.0) / totalTasks;

        return new TaskStatsDTO(
                totalTasks,
                pendingTasks,
                inProgressTasks,
                completedTasks,
                completionPercentage
                );
    }

    public List<TaskResponseDTO> getByDueTasks(LocalDate today, TaskStatus completed) {
        return taskRepository.findByDueDateLessThanAndStatusNot(today, completed)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<TaskResponseDTO> getWeeklyDueTask
            (LocalDate today, LocalDate nextWeek, TaskStatus completed) {
        return taskRepository.findByDueDateGreaterThanAndDueDateLessThanAndStatusNot
                (today, nextWeek, completed)
                .stream().map(this::convertToDTO).toList();
    }

    public List<Task> getTodaysDueTask(LocalDate today, TaskStatus completed) {
        return taskRepository.findByDueDateAndStatusNot(LocalDate.now(), TaskStatus.COMPLETED);
    }
}
