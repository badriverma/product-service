package com.shopsphere.product.repository;

import com.shopsphere.product.entity.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long> {

    List<ProductPrice> findByProductIdOrderByEffectiveFromDesc(Long productId);

    List<ProductPrice> findByVariantIdOrderByEffectiveFromDesc(Long variantId);

    Optional<ProductPrice> findFirstByProductIdAndVariantIsNullAndActiveTrueOrderByEffectiveFromDesc(
            Long productId
    );

    Optional<ProductPrice> findFirstByVariantIdAndActiveTrueOrderByEffectiveFromDesc(
            Long variantId
    );

    boolean existsByProductIdAndVariantIsNullAndActiveTrue(Long productId);

    boolean existsByVariantIdAndActiveTrue(Long variantId);

    List<ProductPrice> findByActiveTrueAndEffectiveFromLessThanEqualAndEffectiveToGreaterThan(
            LocalDateTime effectiveFrom,
            LocalDateTime effectiveTo
    );
}