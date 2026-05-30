package com.petplatform.backend.repository;

import com.petplatform.backend.entity.PostCommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostCommentRepository extends JpaRepository<PostCommentEntity, Long> {
    List<PostCommentEntity> findByPostIdOrderByCreatedAtDesc(Long postId);

    List<PostCommentEntity> findTop2ByPostIdOrderByLikesDescCreatedAtDesc(Long postId);

    void deleteByPostId(Long postId);
}
