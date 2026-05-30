package com.petplatform.backend.repository;

import com.petplatform.backend.common.ProductCategory;
import com.petplatform.backend.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    @Query("""
            select p from ProductEntity p
            where (:category is null or p.category = :category)
              and (:keyword is null or lower(p.name) like lower(concat('%', :keyword, '%'))
                or lower(p.desc) like lower(concat('%', :keyword, '%')))
            """)
    Page<ProductEntity> search(@Param("category") ProductCategory category, @Param("keyword") String keyword, Pageable pageable);
}
