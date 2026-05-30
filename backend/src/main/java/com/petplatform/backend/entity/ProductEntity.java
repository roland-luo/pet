package com.petplatform.backend.entity;

import com.petplatform.backend.common.ProductCategory;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 120)
    public String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    public ProductCategory category;

    @Column(nullable = false, length = 800)
    public String image;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal price;

    @Column(nullable = false)
    public int sales;

    @Column(nullable = false)
    public int stock;

    @Column(name = "description", nullable = false, length = 500)
    public String desc;
}
