package com.tasktracker;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tasktracker.controller.TaskController;
import com.tasktracker.dto.TaskDTO;
import com.tasktracker.service.TaskService;
import com.tasktracker.service.UserService;

@WebMvcTest
public class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @Mock
    private TaskService taskService;

    @Mock
    private UserService userService;

    @InjectMocks
    private TaskController taskController;

    private TaskDTO testTaskDTO;

    @BeforeEach
    void setUp() {
        testTaskDTO = new TaskDTO();
        testTaskDTO.setId(1L);
        testTaskDTO.setTitle("Test Task");
        testTaskDTO.setDescription("Test Description");
        testTaskDTO.setStatus("OPEN");
        testTaskDTO.setDueDate(LocalDate.now().plusDays(7));
    }

    @Test
    @WithMockUser
    void listTasks_Success() throws Exception {
        List<TaskDTO> tasks = Arrays.asList(testTaskDTO);
        when(taskService.listAll()).thenReturn(tasks);

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Task"))
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    @WithMockUser
    void createTask_Success() throws Exception {
        when(taskService.create(any(TaskDTO.class), anyString())).thenReturn(testTaskDTO);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    @WithMockUser
    void getTask_Success() throws Exception {
        when(taskService.get(1L)).thenReturn(testTaskDTO);

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    @WithMockUser
    void updateTask_Success() throws Exception {
        when(taskService.update(any(), any(), anyString())).thenReturn(testTaskDTO);

        mockMvc.perform(put("/api/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    @WithMockUser
    void searchTasks_Success() throws Exception {
        List<TaskDTO> tasks = Arrays.asList(testTaskDTO);
        when(taskService.searchTasks("Test")).thenReturn(tasks);

        mockMvc.perform(get("/api/tasks/search")
                .param("query", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Task"));
    }

    @Test
    @WithMockUser
    void filterTasks_Success() throws Exception {
        List<TaskDTO> tasks = Arrays.asList(testTaskDTO);
        when(taskService.filterByStatus("OPEN")).thenReturn(tasks);

        mockMvc.perform(get("/api/tasks/filter")
                .param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    @WithMockUser
    void assignTask_Success() throws Exception {
        when(taskService.assignToUser(1L, 2L)).thenReturn(testTaskDTO);

        mockMvc.perform(post("/api/tasks/1/assign/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"));
    }
}