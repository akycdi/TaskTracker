package com.tasktracker;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import com.tasktracker.entity.Team;
import com.tasktracker.entity.User;
import com.tasktracker.repository.TeamRepository;

@DataJpaTest
public class TeamRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TeamRepository teamRepository;

    @Test
    void testCreateAndFindTeam() {
        // Arrange
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .build();
        entityManager.persist(user);

        Team team = new Team();
        team.setName("Development Team");
        team.setDescription("Team Description");
        team.setCreatedBy(user);
        entityManager.persist(team);

        entityManager.flush();

        // Act
        Team foundTeam = teamRepository.findById(team.getId()).orElse(null);

        // Assert
        assertNotNull(foundTeam);
        assertEquals("Development Team", foundTeam.getName());
        assertEquals("Team Description", foundTeam.getDescription());
        assertEquals(user.getId(), foundTeam.getCreatedBy().getId());
    }

    @Test
    void testTeamMembers() {
        // Arrange
        User owner = User.builder()
                .username("owner")
                .email("owner@example.com")
                .password("password")
                .build();
        entityManager.persist(owner);

        User member = User.builder()
                .username("member")
                .email("member@example.com")
                .password("password")
                .build();
        entityManager.persist(member);

        Team team = new Team();
        team.setName("Test Team");
        team.setCreatedBy(owner);
        List<User> members = new ArrayList<>();
        members.add(member);
        team.setMembers(members);
        entityManager.persist(team);

        entityManager.flush();

        // Act
        Team foundTeam = teamRepository.findById(team.getId()).orElse(null);

        // Assert
        assertNotNull(foundTeam);
        assertEquals("Test Team", foundTeam.getName());
        assertEquals(1, foundTeam.getMembers().size());
        assertEquals(member.getId(), foundTeam.getMembers().get(0).getId());
    }

    @Test
    void testFindAll() {
        // Arrange
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .build();
        entityManager.persist(user);

        Team team1 = new Team();
        team1.setName("Team 1");
        team1.setCreatedBy(user);
        entityManager.persist(team1);

        Team team2 = new Team();
        team2.setName("Team 2");
        team2.setCreatedBy(user);
        entityManager.persist(team2);

        entityManager.flush();

        // Act
        List<Team> teams = teamRepository.findAll();

        // Assert
        assertEquals(2, teams.size());
        assertTrue(teams.stream().anyMatch(t -> t.getName().equals("Team 1")));
        assertTrue(teams.stream().anyMatch(t -> t.getName().equals("Team 2")));
    }
}