package com.tasktracker.repository;

import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssignedToId(Long userId);
    List<Task> findByStatusIgnoreCase(String status);
    List<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    List<Task> findByAssignedTo(User user);
    List<Task> findByStatus(String status);
}