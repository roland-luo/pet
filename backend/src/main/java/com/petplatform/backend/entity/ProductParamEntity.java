package com.petplatform.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "product_params")
public class ProductParamEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long productId;

    @Column(nullable = false)
    public int sortOrder;

    @Column(nullable = false, length = 40)
    public String label;

    @Column(name = "param_value", nullable = false, length = 80)
    public String value;
}
