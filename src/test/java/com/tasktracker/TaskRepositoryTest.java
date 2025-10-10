package com.tasktracker;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.repository.TaskRepository;

@DataJpaTest
public class TaskRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void testFindByAssignedToId() {
        // Arrange
        User creator = User.builder()
                .username("creator")
                .email("creator@example.com")
                .password("password")
                .build();
        entityManager.persist(creator);

        User assignee = User.builder()
                .username("assignee")
                .email("assignee@example.com")
                .password("password")
                .build();
        entityManager.persist(assignee);

        Task task1 = Task.builder()
                .title("Task 1")
                .description("Description 1")
                .status("OPEN")
                .dueDate(LocalDate.now())
                .createdBy(creator)
                .assignedTo(assignee)
                .build();
        entityManager.persist(task1);

        Task task2 = Task.builder()
                .title("Task 2")
                .description("Description 2")
                .status("IN_PROGRESS")
                .dueDate(LocalDate.now().plusDays(1))
                .createdBy(creator)
                .assignedTo(assignee)
                .build();
        entityManager.persist(task2);

        entityManager.flush();

        // Act
        List<Task> assignedTasks = taskRepository.findByAssignedToId(assignee.getId());

        // Assert
        assertEquals(2, assignedTasks.size());
        assertTrue(assignedTasks.stream().allMatch(t -> t.getAssignedTo().getId().equals(assignee.getId())));
    }

    @Test
    void testFindByStatusIgnoreCase() {
        // Arrange
        User creator = User.builder()
                .username("creator")
                .email("creator@example.com")
                .password("password")
                .build();
        entityManager.persist(creator);

        Task task1 = Task.builder()
                .title("Task 1")
                .description("Description 1")
                .status("OPEN")
                .dueDate(LocalDate.now())
                .createdBy(creator)
                .build();
        entityManager.persist(task1);

        Task task2 = Task.builder()
                .title("Task 2")
                .description("Description 2")
                .status("COMPLETED")
                .dueDate(LocalDate.now().plusDays(1))
                .createdBy(creator)
                .build();
        entityManager.persist(task2);

        Task task3 = Task.builder()
                .title("Task 3")
                .description("Description 3")
                .status("open")  // Testing case insensitivity
                .dueDate(LocalDate.now().plusDays(2))
                .createdBy(creator)
                .build();
        entityManager.persist(task3);

        entityManager.flush();

        // Act
        List<Task> openTasks = taskRepository.findByStatusIgnoreCase("OPEN");
        List<Task> completedTasks = taskRepository.findByStatusIgnoreCase("COMPLETED");

        // Assert
        assertEquals(2, openTasks.size());
        assertEquals(1, completedTasks.size());
        assertTrue(openTasks.stream().allMatch(t -> t.getStatus().equalsIgnoreCase("OPEN")));
        assertTrue(completedTasks.stream().allMatch(t -> t.getStatus().equalsIgnoreCase("COMPLETED")));
    }

    @Test
    void testFindAll() {
        // Arrange
        User creator = User.builder()
                .username("creator")
                .email("creator@example.com")
                .password("password")
                .build();
        entityManager.persist(creator);

        Task task1 = Task.builder()
                .title("Task 1")
                .description("Description 1")
                .status("OPEN")
                .dueDate(LocalDate.now())
                .createdBy(creator)
                .build();
        entityManager.persist(task1);

        Task task2 = Task.builder()
                .title("Task 2")
                .description("Description 2")
                .status("IN_PROGRESS")
                .dueDate(LocalDate.now().plusDays(1))
                .createdBy(creator)
                .build();
        entityManager.persist(task2);

        entityManager.flush();

        // Act
        List<Task> tasks = taskRepository.findAll();

        // Assert
        assertEquals(2, tasks.size());
        assertTrue(tasks.stream().anyMatch(t -> t.getTitle().equals("Task 1")));
        assertTrue(tasks.stream().anyMatch(t -> t.getTitle().equals("Task 2")));
    }
}