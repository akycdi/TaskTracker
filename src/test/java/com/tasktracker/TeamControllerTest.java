package com.tasktracker;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
import com.tasktracker.controller.TeamController;
import com.tasktracker.dto.TeamDTO;
import com.tasktracker.service.TeamService;

@WebMvcTest(controllers = TeamController.class)
public class TeamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @Mock
    private TeamService teamService;

    @InjectMocks
    private TeamController teamController;

    private TeamDTO testTeamDTO;

    @BeforeEach
    void setUp() {
        testTeamDTO = new TeamDTO();
        testTeamDTO.setId(1L);
        testTeamDTO.setName("Test Team");
        testTeamDTO.setDescription("Test Description");
    }

    @Test
    @WithMockUser
    void createTeam_Success() throws Exception {
        when(teamService.create(any(TeamDTO.class), anyString())).thenReturn(testTeamDTO);

        mockMvc.perform(post("/api/teams")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTeamDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Team"))
                .andExpect(jsonPath("$.description").value("Test Description"));
    }

    @Test
    @WithMockUser
    void joinTeam_Success() throws Exception {
        when(teamService.join(1L, "user")).thenReturn(testTeamDTO);

        mockMvc.perform(post("/api/teams/1/join"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Team"));
    }

    @Test
    @WithMockUser
    void listMyTeams_Success() throws Exception {
        List<TeamDTO> teams = Arrays.asList(testTeamDTO);
        when(teamService.listMine(anyString())).thenReturn(teams);

        mockMvc.perform(get("/api/teams/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Team"))
                .andExpect(jsonPath("$[0].description").value("Test Description"));
    }

    @Test
    @WithMockUser
    void assignTaskToTeam_Success() throws Exception {
        mockMvc.perform(post("/api/teams/assign/1/team/1"))
                .andExpect(status().isOk());
    }

    @Test
    public void accessWithoutAuth_Fail() throws Exception {
        mockMvc.perform(get("/api/teams/me"))
                .andExpect(status().isUnauthorized());
    }
}