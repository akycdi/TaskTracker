package com.tasktracker.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private String status;
    private Long assignedToId;
}
