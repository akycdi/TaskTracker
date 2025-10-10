package com.tasktracker.service;

import com.tasktracker.dto.TaskDTO;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing tasks in the TaskTracker system.
 * Handles business logic for task creation, updates, assignments, and queries.
 *
 * This service provides methods for:
 * - Creating and updating tasks
 * - Assigning tasks to users and teams
 * - Searching and filtering tasks
 * - Managing task status
 *
 * @author TaskTracker
 * @version 1.0
 */
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new task in the system.
     *
     * @param dto The task data transfer object containing task details
     * @param creatorUsername The username of the task creator
     * @return The created task as a DTO
     * @throws RuntimeException if the creator is not found
     */
    public TaskDTO create(TaskDTO dto, String creatorUsername) {
        User creator = userRepository.findByUsername(creatorUsername).orElseThrow();
        Task t = Task.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .dueDate(dto.getDueDate())
                .status(dto.getStatus() == null ? "OPEN" : dto.getStatus())
                .createdBy(creator)
                .build();
        if (dto.getAssignedToId() != null) {
            User assignee = userRepository.findById(dto.getAssignedToId()).orElseThrow();
            t.setAssignedTo(assignee);
        }
        Task saved = taskRepository.save(t);
        return convertToDTO(saved);
    }

    /**
     * Retrieves all tasks in the system.
     *
     * @return List of all tasks as DTOs
     */
    public List<TaskDTO> listAll() {
        return taskRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Searches for tasks by title or description.
     * The search is case-insensitive and matches partial text.
     *
     * @param query The search query string
     * @return List of matching tasks as DTOs
     */
    public List<TaskDTO> searchTasks(String query) {
        return taskRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> filterByStatus(String status) {
        return taskRepository.findByStatus(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TaskDTO assignToUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();
        task.setAssignedTo(user);
        return convertToDTO(taskRepository.save(task));
    }

    public TaskDTO updateStatus(Long taskId, String status) {
        Task task = taskRepository.findById(taskId).orElseThrow();
        task.setStatus(status);
        return convertToDTO(taskRepository.save(task));
    }

    private TaskDTO convertToDTO(Task t) {
        TaskDTO d = new TaskDTO();
        d.setId(t.getId());
        d.setTitle(t.getTitle());
        d.setDescription(t.getDescription());
        d.setDueDate(t.getDueDate());
        d.setStatus(t.getStatus());
        if (t.getAssignedTo() != null) {
            d.setAssignedToId(t.getAssignedTo().getId());
        }
        return d;
    }

    public TaskDTO get(Long id) {
        Task t = taskRepository.findById(id).orElseThrow();
        TaskDTO d = new TaskDTO();
        d.setId(t.getId()); d.setTitle(t.getTitle()); d.setDescription(t.getDescription());
        d.setDueDate(t.getDueDate()); d.setStatus(t.getStatus());
        if (t.getAssignedTo() != null) d.setAssignedToId(t.getAssignedTo().getId());
        return d;
    }

    public TaskDTO update(Long id, TaskDTO dto, String username) {
        Task t = taskRepository.findById(id).orElseThrow();
        if (dto.getTitle() != null) t.setTitle(dto.getTitle());
        if (dto.getDescription() != null) t.setDescription(dto.getDescription());
        if (dto.getDueDate() != null) t.setDueDate(dto.getDueDate());
        if (dto.getStatus() != null) t.setStatus(dto.getStatus());
        if (dto.getAssignedToId() != null) {
            User assignee = userRepository.findById(dto.getAssignedToId()).orElseThrow();
            t.setAssignedTo(assignee);
        }
        Task saved = taskRepository.save(t);
        TaskDTO d = new TaskDTO();
        d.setId(saved.getId()); d.setTitle(saved.getTitle()); d.setDescription(saved.getDescription());
        d.setDueDate(saved.getDueDate()); d.setStatus(saved.getStatus());
        if (saved.getAssignedTo() != null) d.setAssignedToId(saved.getAssignedTo().getId());
        return d;
    }

    public void delete(Long id) {
        taskRepository.deleteById(id);
    }

    public List<TaskDTO> getAssignedTasks(Long userId) {
        return taskRepository.findByAssignedToId(userId).stream().map(t -> {
            TaskDTO d = new TaskDTO();
            d.setId(t.getId()); d.setTitle(t.getTitle()); d.setDescription(t.getDescription());
            d.setDueDate(t.getDueDate()); d.setStatus(t.getStatus());
            if (t.getAssignedTo() != null) d.setAssignedToId(t.getAssignedTo().getId());
            return d;
        }).collect(Collectors.toList());
    }

    public TaskDTO markComplete(Long taskId, String username) {
        Task t = taskRepository.findById(taskId).orElseThrow();
        t.setStatus("COMPLETED");
        Task saved = taskRepository.save(t);
        TaskDTO d = new TaskDTO();
        d.setId(saved.getId()); d.setTitle(saved.getTitle()); d.setStatus(saved.getStatus());
        return d;
    }

    public TaskDTO assignTask(Long taskId, Long assigneeId, String username) {
        Task t = taskRepository.findById(taskId).orElseThrow();
        User assignee = userRepository.findById(assigneeId).orElseThrow();
        t.setAssignedTo(assignee);
        Task saved = taskRepository.save(t);
        TaskDTO d = new TaskDTO();
        d.setId(saved.getId()); d.setAssignedToId(assigneeId); d.setStatus(saved.getStatus());
        return d;
    }

    public List<TaskDTO> listByStatus(String status) {
        return taskRepository.findByStatusIgnoreCase(status).stream().map(t -> {
            TaskDTO d = new TaskDTO(); d.setId(t.getId()); d.setTitle(t.getTitle()); d.setStatus(t.getStatus());
            if (t.getAssignedTo() != null) d.setAssignedToId(t.getAssignedTo().getId());
            return d;
        }).collect(Collectors.toList());
    }

    public List<TaskDTO> search(String q) {
        String lower = q.toLowerCase();
        return taskRepository.findAll().stream().filter(t -> (t.getTitle() != null && t.getTitle().toLowerCase().contains(lower)) || (t.getDescription() != null && t.getDescription().toLowerCase().contains(lower))).map(t -> {
            TaskDTO d = new TaskDTO(); d.setId(t.getId()); d.setTitle(t.getTitle()); d.setDescription(t.getDescription()); d.setStatus(t.getStatus());
            if (t.getAssignedTo() != null) d.setAssignedToId(t.getAssignedTo().getId());
            return d;
        }).collect(Collectors.toList());
    }
}