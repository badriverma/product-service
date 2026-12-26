package com.shopsphere.product.repository;

import com.shopsphere.product.entity.ProductAttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductAttributeValueRepository extends JpaRepository<ProductAttributeValue, Long> {

    List<ProductAttributeValue> findByProductId(Long productId);

    List<ProductAttributeValue> findByVariantId(Long variantId);

    boolean existsByProductIdAndAttributeIdAndVariantIsNull(
            Long productId,
            Long attributeId
    );

    boolean existsByVariantIdAndAttributeId(Long variantId, Long attributeId);
}