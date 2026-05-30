package com.petplatform.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "post_comments")
public class PostCommentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long postId;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 500)
    public String content;

    @Column(nullable = false)
    public int likes;

    @Column(nullable = false)
    public LocalDateTime createdAt;
}
