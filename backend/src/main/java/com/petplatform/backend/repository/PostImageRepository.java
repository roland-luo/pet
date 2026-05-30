package com.petplatform.backend.repository;

import com.petplatform.backend.entity.PostImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostImageRepository extends JpaRepository<PostImageEntity, Long> {
    List<PostImageEntity> findByPostIdOrderBySortOrderAsc(Long postId);

    void deleteByPostId(Long postId);
}
