package com.tasktracker.dto;

import java.time.LocalDateTime;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class AttachmentDTO {
    private Long id;
    private Long taskId;
    @NotBlank
    private String fileName;
    @NotBlank
    private String fileUrl;
    private LocalDateTime uploadedAt;
}
