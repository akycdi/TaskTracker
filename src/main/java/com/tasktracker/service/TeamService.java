package com.tasktracker.service;

import com.tasktracker.dto.TeamDTO;
import com.tasktracker.entity.Team;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.repository.TeamRepository;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeamService {
	private final TeamRepository teamRepository;
	private final UserRepository userRepository;
	private final TaskRepository taskRepository;

	public TeamService(TeamRepository teamRepository, UserRepository userRepository, TaskRepository taskRepository) {
		this.teamRepository = teamRepository;
		this.userRepository = userRepository;
		this.taskRepository = taskRepository;
	}

	public TeamDTO create(TeamDTO dto, String creatorUsername) {
		User creator = userRepository.findByUsername(creatorUsername).orElseThrow();
		Team t = new Team();
		t.setName(dto.getName());
		t.setDescription(dto.getDescription());
		t.setCreatedBy(creator);
		Team saved = teamRepository.save(t);
		TeamDTO out = new TeamDTO();
		out.setId(saved.getId());
		out.setName(saved.getName());
		out.setDescription(saved.getDescription());
		out.setCreatedById(creator.getId());
		return out;
	}

	public TeamDTO join(Long teamId, String username) {
		Team team = teamRepository.findById(teamId).orElseThrow();
		User user = userRepository.findByUsername(username).orElseThrow();
		List<User> members = team.getMembers();
		if (members == null) {
			members = new java.util.ArrayList<>();
			team.setMembers(members);
		}
		if (members.stream().noneMatch(u -> u.getId().equals(user.getId()))) {
			members.add(user);
		}
		Team saved = teamRepository.save(team);
		TeamDTO out = new TeamDTO();
		out.setId(saved.getId());
		out.setName(saved.getName());
		out.setDescription(saved.getDescription());
		out.setCreatedById(saved.getCreatedBy() == null ? null : saved.getCreatedBy().getId());
		out.setMemberIds(saved.getMembers() == null ? java.util.List.of() : saved.getMembers().stream().map(User::getId).collect(Collectors.toList()));
		return out;
	}

	public List<TeamDTO> listMine(String username) {
		User user = userRepository.findByUsername(username).orElseThrow();
		return teamRepository.findAll().stream()
				.filter(t -> (t.getMembers() != null && t.getMembers().stream().anyMatch(u -> u.getId().equals(user.getId()))) || (t.getCreatedBy() != null && t.getCreatedBy().getId().equals(user.getId())))
				.map(t -> {
					TeamDTO d = new TeamDTO();
					d.setId(t.getId()); d.setName(t.getName()); d.setDescription(t.getDescription());
					d.setCreatedById(t.getCreatedBy() == null ? null : t.getCreatedBy().getId());
					d.setMemberIds(t.getMembers() == null ? java.util.List.of() : t.getMembers().stream().map(User::getId).collect(Collectors.toList()));
					return d;
				}).collect(Collectors.toList());
	}

	public void assignTaskToTeam(Long taskId, Long teamId, String username) {
		// Only require authentication; authorization can be tightened later
		Task task = taskRepository.findById(taskId).orElseThrow();
		Team team = teamRepository.findById(teamId).orElseThrow();
		task.setTeam(team);
		taskRepository.save(task);
	}
}


