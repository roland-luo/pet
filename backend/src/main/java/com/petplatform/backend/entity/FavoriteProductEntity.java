package com.petplatform.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorite_products", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class FavoriteProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    @Column(name = "product_id", nullable = false)
    public Long productId;

    @Column(nullable = false)
    public LocalDateTime createdAt;
}
