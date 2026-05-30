package com.petplatform.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 40)
    public String nickname;

    @Column(nullable = false, length = 800)
    public String avatar;

    @Column(nullable = false, length = 120)
    public String bio;

    @Column(nullable = false)
    public LocalDateTime createdAt;
}
