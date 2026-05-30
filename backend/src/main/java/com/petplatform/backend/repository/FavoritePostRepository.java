package com.petplatform.backend.repository;

import com.petplatform.backend.entity.FavoritePostEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritePostRepository extends JpaRepository<FavoritePostEntity, Long> {
    Optional<FavoritePostEntity> findByUserIdAndPostId(Long userId, Long postId);

    boolean existsByUserIdAndPostId(Long userId, Long postId);

    List<FavoritePostEntity> findByUserIdOrderByCreatedAtDesc(Long userId);

    void deleteByPostId(Long postId);
}
