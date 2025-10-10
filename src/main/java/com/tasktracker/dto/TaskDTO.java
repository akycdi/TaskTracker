package com.tasktracker.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TaskDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String title;
    private String description;
    private LocalDate dueDate;
    private String status;
    private Long assignedToId;
}
