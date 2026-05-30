package com.petplatform.backend.repository;

import com.petplatform.backend.entity.PetProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetProfileRepository extends JpaRepository<PetProfileEntity, Long> {
    List<PetProfileEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}
