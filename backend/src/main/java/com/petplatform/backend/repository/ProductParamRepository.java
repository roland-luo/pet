package com.petplatform.backend.repository;

import com.petplatform.backend.entity.ProductParamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductParamRepository extends JpaRepository<ProductParamEntity, Long> {
    List<ProductParamEntity> findByProductIdOrderBySortOrderAsc(Long productId);
}
