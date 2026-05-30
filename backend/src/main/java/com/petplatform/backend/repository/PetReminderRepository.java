package com.petplatform.backend.repository;

import com.petplatform.backend.entity.PetReminderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetReminderRepository extends JpaRepository<PetReminderEntity, Long> {
    List<PetReminderEntity> findByUserIdOrderByDoneAscDateAsc(Long userId);

    void deleteByPetId(Long petId);
}
