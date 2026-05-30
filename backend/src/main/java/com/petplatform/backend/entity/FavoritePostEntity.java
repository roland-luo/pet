package com.petplatform.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorite_posts", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "post_id"}))
public class FavoritePostEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    @Column(name = "post_id", nullable = false)
    public Long postId;

    @Column(nullable = false)
    public LocalDateTime createdAt;
}
