package com.tasktracker.dto;

import java.time.LocalDateTime;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;


@Data
public class CommentDTO {
    private Long id;
    private Long taskId;
    private Long authorId;
    @NotBlank
    private String content;
    private LocalDateTime createdAt;
}
