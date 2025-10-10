package com.tasktracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity representing a user in the TaskTracker system.
 * This entity stores user authentication and profile information.
 *
 * @author TaskTracker
 * @version 1.0
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users")
public class User {
    /** Unique identifier for the user */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique username for authentication */
    @Column(unique = true, nullable = false)
    private String username;

    /** User's email address, used for communication and recovery */
    @Column(unique = true, nullable = false)
    private String email;

    /** BCrypt hashed password */
    @Column(nullable = false)
    private String password;

    /** User's role in the system (ROLE_USER, ROLE_ADMIN) */
    private String role;

    /** Timestamp when the user account was created */
    private LocalDateTime createdAt;
}