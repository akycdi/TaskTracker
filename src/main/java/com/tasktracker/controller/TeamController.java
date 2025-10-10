package com.tasktracker.controller;

import com.tasktracker.dto.TeamDTO;
import com.tasktracker.service.TeamService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {
	private final TeamService teamService;

	public TeamController(TeamService teamService) {
		this.teamService = teamService;
	}

	@PostMapping
	public TeamDTO create(@RequestBody TeamDTO dto, @AuthenticationPrincipal UserDetails user) {
		return teamService.create(dto, user.getUsername());
	}

	@PostMapping("/{teamId}/join")
	public TeamDTO join(@PathVariable Long teamId, @AuthenticationPrincipal UserDetails user) {
		return teamService.join(teamId, user.getUsername());
	}

	@GetMapping("/me")
	public List<TeamDTO> myTeams(@AuthenticationPrincipal UserDetails user) {
		return teamService.listMine(user.getUsername());
	}

	@PostMapping("/assign/{taskId}/team/{teamId}")
	public void assignTaskToTeam(@PathVariable Long taskId, @PathVariable Long teamId, @AuthenticationPrincipal UserDetails user) {
		teamService.assignTaskToTeam(taskId, teamId, user.getUsername());
	}
}


