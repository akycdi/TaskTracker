package com.tasktracker.dto;

import java.util.List;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class TeamDTO {
    private Long id;
    @NotBlank
    private String name;
    private String description;
    private Long createdById;
    private List<Long> memberIds;
}
