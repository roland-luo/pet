package com.petplatform.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "product_tags")
public class ProductTagEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long productId;

    @Column(nullable = false)
    public int sortOrder;

    @Column(nullable = false, length = 30)
    public String tag;
}
