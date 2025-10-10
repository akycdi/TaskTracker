package com.tasktracker.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;


@Data
public class UserDTO {
    private Long id;
    private String username;
    @Email
    private String email;
    @Size(min = 6, max = 100)
    private String password; // optional for updates
}
