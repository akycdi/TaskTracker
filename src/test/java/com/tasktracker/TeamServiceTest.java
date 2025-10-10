package com.tasktracker;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tasktracker.dto.TeamDTO;
import com.tasktracker.entity.Team;
import com.tasktracker.entity.User;
import com.tasktracker.repository.TeamRepository;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.TeamService;

@ExtendWith(MockitoExtension.class)
public class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TeamService teamService;

    private User testUser;
    private Team testTeam;
    private TeamDTO testTeamDTO;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .build();

        testTeam = new Team();
        testTeam.setId(1L);
        testTeam.setName("Test Team");
        testTeam.setDescription("Test Description");
        testTeam.setCreatedBy(testUser);

        testTeamDTO = new TeamDTO();
        testTeamDTO.setName("Test Team");
        testTeamDTO.setDescription("Test Description");
    }

    @Test
    void createTeam_Success() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
        when(teamRepository.save(any(Team.class))).thenReturn(testTeam);

        // Act
        TeamDTO result = teamService.create(testTeamDTO, "testuser");

        // Assert
        assertNotNull(result);
        assertEquals(testTeamDTO.getName(), result.getName());
        assertEquals(testTeamDTO.getDescription(), result.getDescription());
        verify(teamRepository).save(any(Team.class));
    }

    @Test
    void joinTeam_Success() {
        // Arrange
        when(teamRepository.findById(anyLong())).thenReturn(Optional.of(testTeam));
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
        when(teamRepository.save(any(Team.class))).thenReturn(testTeam);

        // Act
        TeamDTO result = teamService.join(1L, "testuser");

        // Assert
        assertNotNull(result);
        verify(teamRepository).save(any(Team.class));
    }

    @Test
    void listMyTeams_Success() {
        // Arrange
        testTeam.setMembers(Arrays.asList(testUser));
        List<Team> teams = Arrays.asList(testTeam);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(teamRepository.findAll()).thenReturn(teams);

        // Act
        List<TeamDTO> result = teamService.listMine("testuser");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testTeam.getName(), result.get(0).getName());
    }

    @Test
    void joinTeam_TeamNotFound() {
        // Arrange
        when(teamRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> teamService.join(1L, "testuser"));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void joinTeam_UserNotFound() {
        // Arrange
        when(teamRepository.findById(anyLong())).thenReturn(Optional.of(testTeam));
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> teamService.join(1L, "testuser"));
        verify(teamRepository, never()).save(any(Team.class));
    }
}