package com.petplatform.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pet_profiles")
public class PetProfileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 40)
    public String name;

    @Column(nullable = false, length = 30)
    public String species;

    @Column(nullable = false, length = 50)
    public String breed;

    public LocalDate birthday;

    @Column(nullable = false, length = 20)
    public String weight;

    @Column(nullable = false, length = 200)
    public String vaccine;

    @Column(nullable = false, length = 200)
    public String deworm;

    @Column(nullable = false, length = 200)
    public String allergies;

    @Column(nullable = false, length = 800)
    public String avatar;

    @Column(nullable = false)
    public LocalDateTime createdAt;
}
