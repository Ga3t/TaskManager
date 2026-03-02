package com.ga3t.taskmanager.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name="task")
@Data
public class TaskEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="title", nullable = false, columnDefinition = "VARCHAR(255)")
    private String title;

    @Column(name="description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name="status",  nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name="priority", nullable = false)
    private Priority priority;

    @Column(name="createAt", nullable = false)
    private LocalDateTime createAt;

    @Column(name="updatedAt", nullable = false)
    private LocalDateTime updateAt;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id", nullable = false)
    private UserEntity user;

    @PrePersist
    protected void onCreate() {
        createAt = LocalDateTime.now();
        updateAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateAt = LocalDateTime.now();
    }
}

