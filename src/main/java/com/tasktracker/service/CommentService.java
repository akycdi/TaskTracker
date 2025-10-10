package com.tasktracker.service;

import com.tasktracker.dto.CommentDTO;
import com.tasktracker.entity.Comment;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.repository.CommentRepository;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {
	private final CommentRepository commentRepository;
	private final TaskRepository taskRepository;
	private final UserRepository userRepository;

	public CommentService(CommentRepository commentRepository, TaskRepository taskRepository, UserRepository userRepository) {
		this.commentRepository = commentRepository;
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
	}

	public CommentDTO add(Long taskId, String content, String username) {
		Task task = taskRepository.findById(taskId).orElseThrow();
		User author = userRepository.findByUsername(username).orElseThrow();
		Comment c = Comment.builder()
				.task(task)
				.author(author)
				.content(content)
				.createdAt(LocalDateTime.now())
				.build();
		Comment saved = commentRepository.save(c);
		CommentDTO d = new CommentDTO();
		d.setId(saved.getId()); d.setTaskId(taskId); d.setAuthorId(author.getId()); d.setContent(saved.getContent()); d.setCreatedAt(saved.getCreatedAt());
		return d;
	}

	public List<CommentDTO> list(Long taskId) {
		return commentRepository.findByTaskId(taskId).stream().map(c -> {
			CommentDTO d = new CommentDTO();
			d.setId(c.getId()); d.setTaskId(taskId); d.setAuthorId(c.getAuthor() == null ? null : c.getAuthor().getId());
			d.setContent(c.getContent()); d.setCreatedAt(c.getCreatedAt());
			return d;
		}).collect(Collectors.toList());
	}
}


