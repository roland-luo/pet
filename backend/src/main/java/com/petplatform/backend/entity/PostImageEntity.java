package com.petplatform.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "post_images")
public class PostImageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long postId;

    @Column(nullable = false)
    public int sortOrder;

    @Column(nullable = false, length = 800)
    public String url;
}
