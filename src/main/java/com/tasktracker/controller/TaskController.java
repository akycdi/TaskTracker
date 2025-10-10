package com.tasktracker.controller;

import com.tasktracker.dto.TaskDTO;
import com.tasktracker.service.TaskService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing tasks in the TaskTracker system.
 * Provides endpoints for creating, reading, updating, and deleting tasks,
 * as well as searching and filtering tasks.
 *
 * @author TaskTracker
 * @version 1.0
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;
    private final com.tasktracker.service.UserService userService;

    public TaskController(TaskService taskService, com.tasktracker.service.UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    /**
     * Retrieves all tasks in the system.
     *
     * @return List of all tasks
     */
    @GetMapping
    public List<TaskDTO> list() {
        return taskService.listAll();
    }

    /**
     * Creates a new task.
     *
     * @param dto The task data
     * @param user The authenticated user creating the task
     * @return The created task
     */
    @PostMapping
    public TaskDTO create(@RequestBody TaskDTO dto, @AuthenticationPrincipal UserDetails user) {
        return taskService.create(dto, user.getUsername());
    }

    /**
     * Retrieves a specific task by ID.
     *
     * @param id The task ID
     * @return The requested task
     */
    @GetMapping("/{id}")
    public TaskDTO get(@PathVariable Long id) {
        return taskService.get(id);
    }

    /**
     * Updates an existing task.
     *
     * @param id The task ID to update
     * @param dto The updated task data
     * @param user The authenticated user making the update
     * @return The updated task
     */
    @PutMapping("/{id}")
    public TaskDTO update(@PathVariable Long id, @RequestBody TaskDTO dto, @AuthenticationPrincipal UserDetails user) {
        return taskService.update(id, dto, user.getUsername());
    }

    /**
     * Deletes a task.
     *
     * @param id The ID of the task to delete
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }

    /**
     * Retrieves all tasks assigned to a specific user.
     *
     * @param userId The ID of the user
     * @return List of tasks assigned to the user
     */
    @GetMapping("/assigned/{userId}")
    public List<TaskDTO> assigned(@PathVariable Long userId) {
        return taskService.getAssignedTasks(userId);
    }

    @GetMapping("/search")
    public List<TaskDTO> search(@RequestParam String query) {
        return taskService.searchTasks(query);
    }

    @GetMapping("/filter")
    public List<TaskDTO> filter(@RequestParam String status) {
        return taskService.filterByStatus(status);
    }

    @PostMapping("/{taskId}/assign/{userId}")
    public TaskDTO assignToUser(@PathVariable Long taskId, @PathVariable Long userId) {
        return taskService.assignToUser(taskId, userId);
    }

    @PutMapping("/{taskId}/status")
    public TaskDTO updateStatus(@PathVariable Long taskId, @RequestParam String status) {
        return taskService.updateStatus(taskId, status);
    }

    @PostMapping("/{id}/complete")
    public TaskDTO complete(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        return taskService.markComplete(id, user.getUsername());
    }

    @PostMapping("/{id}/assign/{assigneeId}")
    public TaskDTO assign(@PathVariable Long id, @PathVariable Long assigneeId,
            @AuthenticationPrincipal UserDetails user) {
        return taskService.assignTask(id, assigneeId, user.getUsername());
    }

    @GetMapping("/status/{status}")
    public List<TaskDTO> byStatus(@PathVariable String status) {
        return taskService.listByStatus(status);
    }

    @GetMapping("/me")
    public List<TaskDTO> myTasks(@AuthenticationPrincipal UserDetails user) {
        com.tasktracker.dto.UserDTO u = userService.getByUsername(user.getUsername());
        return taskService.getAssignedTasks(u.getId());
    }
}