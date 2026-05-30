package com.petplatform.backend.entity;

import com.petplatform.backend.common.ReminderType;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pet_reminders")
public class PetReminderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false)
    public Long petId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    public ReminderType type;

    @Column(nullable = false, length = 80)
    public String title;

    @Column(nullable = false)
    public LocalDate date;

    @Column(nullable = false, length = 200)
    public String note;

    @Column(nullable = false)
    public boolean done;

    @Column(nullable = false)
    public LocalDateTime createdAt;
}
