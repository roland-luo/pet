package com.petplatform.backend.entity;

import com.petplatform.backend.common.PostCategory;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
public class PostEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 80)
    public String title;

    @Column(nullable = false, columnDefinition = "text")
    public String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    public PostCategory category;

    @Column(nullable = false)
    public int likes;

    @Column(nullable = false)
    public int views;

    @Column(nullable = false)
    public LocalDateTime createdAt;

    @Column(nullable = false)
    public LocalDateTime updatedAt;
}
