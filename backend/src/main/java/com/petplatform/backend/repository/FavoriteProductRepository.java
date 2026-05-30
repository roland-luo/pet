package com.petplatform.backend.repository;

import com.petplatform.backend.entity.FavoriteProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteProductRepository extends JpaRepository<FavoriteProductEntity, Long> {
    Optional<FavoriteProductEntity> findByUserIdAndProductId(Long userId, Long productId);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    List<FavoriteProductEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}
