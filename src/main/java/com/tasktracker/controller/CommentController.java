package com.tasktracker.controller;

import com.tasktracker.dto.CommentDTO;
import com.tasktracker.service.CommentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	@PostMapping("/task/{taskId}")
	public CommentDTO add(@PathVariable Long taskId, @RequestBody CommentDTO dto, @AuthenticationPrincipal UserDetails user) {
		return commentService.add(taskId, dto.getContent(), user.getUsername());
	}

	@GetMapping("/task/{taskId}")
	public List<CommentDTO> list(@PathVariable Long taskId) {
		return commentService.list(taskId);
	}
}


