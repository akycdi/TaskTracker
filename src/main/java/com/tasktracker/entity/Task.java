package com.tasktracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

/**
 * Entity representing a task in the TaskTracker system.
 * Tasks are the core entity of the system, representing work items that can be assigned to users and teams.
 *
 * @author TaskTracker
 * @version 1.0
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {
    /** Unique identifier for the task */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Title of the task */
    private String title;

    /** Detailed description of the task */
    @Column(length = 4096)
    private String description;

    /** Due date for task completion */
    private LocalDate dueDate;

    /** Current status of the task (OPEN, IN_PROGRESS, COMPLETED) */
    private String status;

    /** User who created the task */
    @ManyToOne(fetch = FetchType.LAZY)
    private User createdBy;

    /** User to whom the task is assigned */
    @ManyToOne(fetch = FetchType.LAZY)
    private User assignedTo;

    /** Team to which the task belongs */
    @ManyToOne(fetch = FetchType.LAZY)
    private Team team;
}