package com.tasktracker.repository;

import com.tasktracker.entity.Team;
import com.tasktracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByMembers(User member);
}
