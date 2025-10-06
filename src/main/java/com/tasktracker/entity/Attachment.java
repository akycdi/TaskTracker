package com.tasktracker.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;


@Entity
class Attachment {
    @Id @GeneratedValue
    private Long id;
    private String fileName;
    private String fileUrl;
    @ManyToOne private Task task;
    private LocalDateTime uploadedAt;
}
