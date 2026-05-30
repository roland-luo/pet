package com.petplatform.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class CartItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    @Column(name = "product_id", nullable = false)
    public Long productId;

    @Column(nullable = false)
    public int quantity;

    @Column(nullable = false)
    public boolean selected;
}
