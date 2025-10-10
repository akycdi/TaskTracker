package com.tasktracker.controller;

import com.tasktracker.dto.TaskDTO;
import com.tasktracker.service.TaskService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;
    private final com.tasktracker.service.UserService userService;

    public TaskController(TaskService taskService, com.tasktracker.service.UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping
    public List<TaskDTO> list() {
        return taskService.listAll();
    }

    @PostMapping
    public TaskDTO create(@RequestBody TaskDTO dto, @AuthenticationPrincipal UserDetails user) {
        return taskService.create(dto, user.getUsername());
    }

    @GetMapping("/{id}")
    public TaskDTO get(@PathVariable Long id) {
        return taskService.get(id);
    }

    @PutMapping("/{id}")
    public TaskDTO update(@PathVariable Long id, @RequestBody TaskDTO dto, @AuthenticationPrincipal UserDetails user) {
        return taskService.update(id, dto, user.getUsername());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }

    @GetMapping("/assigned/{userId}")
    public List<TaskDTO> assigned(@PathVariable Long userId) {
        return taskService.getAssignedTasks(userId);
    }

    @PostMapping("/{id}/complete")
    public TaskDTO complete(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        return taskService.markComplete(id, user.getUsername());
    }

    @PostMapping("/{id}/assign/{assigneeId}")
    public TaskDTO assign(@PathVariable Long id, @PathVariable Long assigneeId, @AuthenticationPrincipal UserDetails user) {
        return taskService.assignTask(id, assigneeId, user.getUsername());
    }

    @GetMapping("/status/{status}")
    public List<TaskDTO> byStatus(@PathVariable String status) {
        return taskService.listByStatus(status);
    }

    @GetMapping("/search")
    public List<TaskDTO> search(@RequestParam String q) {
        return taskService.search(q);
    }

    @GetMapping("/me")
    public List<TaskDTO> myTasks(@AuthenticationPrincipal UserDetails user) {
        com.tasktracker.dto.UserDTO u = userService.getByUsername(user.getUsername());
        return taskService.getAssignedTasks(u.getId());
    }
}