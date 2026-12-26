package com.shopsphere.product.repository;

import com.shopsphere.product.entity.ProductReview;
import com.shopsphere.product.enums.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    Optional<ProductReview> findByReviewUuid(String reviewUuid);

    boolean existsByProductIdAndCustomerUuid(Long productId, String customerUuid);

    boolean existsByProductIdAndCustomerUuidAndIdNot(
            Long productId,
            String customerUuid,
            Long id
    );

    Page<ProductReview> findByProductIdAndStatus(
            Long productId,
            ReviewStatus status,
            Pageable pageable
    );

    long countByProductIdAndStatus(Long productId, ReviewStatus status);
}