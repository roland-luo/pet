package com.petplatform.backend.repository;

import com.petplatform.backend.entity.ProductTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductTagRepository extends JpaRepository<ProductTagEntity, Long> {
    List<ProductTagEntity> findByProductIdOrderBySortOrderAsc(Long productId);
}
