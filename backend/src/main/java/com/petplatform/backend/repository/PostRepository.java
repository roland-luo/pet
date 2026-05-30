package com.petplatform.backend.repository;

import com.petplatform.backend.common.PostCategory;
import com.petplatform.backend.entity.PostEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
    @Query("""
            select p from PostEntity p
            where (:category is null or p.category = :category)
              and (:keyword is null or lower(p.title) like lower(concat('%', :keyword, '%'))
                or lower(p.content) like lower(concat('%', :keyword, '%')))
            """)
    Page<PostEntity> search(@Param("category") PostCategory category, @Param("keyword") String keyword, Pageable pageable);

    List<PostEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}
