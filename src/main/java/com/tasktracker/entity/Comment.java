package com.tasktracker.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
class Comment {
    @Id @GeneratedValue
    private Long id;
    private String content;
    @ManyToOne private User author;
    @ManyToOne private Task task;
    private LocalDateTime createdAt;
}