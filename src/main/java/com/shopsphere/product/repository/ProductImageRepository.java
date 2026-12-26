package com.shopsphere.product.repository;

import com.shopsphere.product.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProductIdOrderByDisplayOrderAsc(Long productId);

    List<ProductImage> findByVariantIdOrderByDisplayOrderAsc(Long variantId);

    boolean existsByProductIdAndPrimaryImageTrue(Long productId);

    boolean existsByProductIdAndVariantIdAndPrimaryImageTrue(Long productId, Long variantId);

    long countByProductId(Long productId);
}