package com.tasktracker;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tasktracker.dto.TaskDTO;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.TaskService;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private User testUser;
    private Task testTask;
    private TaskDTO testTaskDTO;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .build();

        testTask = Task.builder()
            .id(1L)
            .title("Test Task")
            .description("Test Description")
            .status("OPEN")
            .dueDate(LocalDate.now().plusDays(7))
            .createdBy(testUser)
            .build();

        testTaskDTO = new TaskDTO();
        testTaskDTO.setTitle("Test Task");
        testTaskDTO.setDescription("Test Description");
        testTaskDTO.setStatus("OPEN");
        testTaskDTO.setDueDate(LocalDate.now().plusDays(7));
    }

    @Test
    void createTask_Success() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        // Act
        TaskDTO result = taskService.create(testTaskDTO, "testuser");

        // Assert
        assertNotNull(result);
        assertEquals(testTaskDTO.getTitle(), result.getTitle());
        assertEquals(testTaskDTO.getDescription(), result.getDescription());
        assertEquals(testTaskDTO.getStatus(), result.getStatus());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void listAllTasks_Success() {
        // Arrange
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findAll()).thenReturn(tasks);

        // Act
        List<TaskDTO> result = taskService.listAll();

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testTask.getTitle(), result.get(0).getTitle());
    }

    @Test
    void searchTasks_Success() {
        // Arrange
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(anyString(), anyString()))
            .thenReturn(tasks);

        // Act
        List<TaskDTO> result = taskService.searchTasks("Test");

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testTask.getTitle(), result.get(0).getTitle());
    }

    @Test
    void filterTasksByStatus_Success() {
        // Arrange
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByStatus(anyString())).thenReturn(tasks);

        // Act
        List<TaskDTO> result = taskService.filterByStatus("OPEN");

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("OPEN", result.get(0).getStatus());
    }

    @Test
    void assignTaskToUser_Success() {
        // Arrange
        User assignee = User.builder().id(2L).username("assignee").build();
        when(taskRepository.findById(anyLong())).thenReturn(Optional.of(testTask));
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(assignee));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        // Act
        TaskDTO result = taskService.assignToUser(1L, 2L);

        // Assert
        assertNotNull(result);
        verify(taskRepository).save(any(Task.class));
    }
}