package com.shopsphere.product.repository;

import com.shopsphere.product.entity.ProductStatusHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductStatusHistoryRepository extends JpaRepository<ProductStatusHistory, Long> {

    Page<ProductStatusHistory> findByProductIdOrderByChangedAtDesc(
            Long productId,
            Pageable pageable);
}