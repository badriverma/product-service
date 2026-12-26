package com.shopsphere.product.repository;

import com.shopsphere.product.entity.Product;
import com.shopsphere.product.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductUuid(String productUuid);

    boolean existsByProductUuid(String productUuid);

    boolean existsByProductCode(String productCode);

    boolean existsBySlug(String slug);

    boolean existsByProductCodeAndIdNot(String productCode, Long id);

    boolean existsBySlugAndIdNot(String slug, Long id);

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByBrandId(Long brandId);

    Page<Product> findByFeaturedTrueAndStatus(ProductStatus status, Pageable pageable);


    @Query("""
            SELECT p FROM Product p
            WHERE p.status <> :deletedStatus
            AND (
                :search IS NULL
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))
            )
            AND (:status IS NULL OR p.status = :status)
            AND (:categoryId IS NULL OR p.category.id = :categoryId)
            AND (:brandId IS NULL OR p.brand.id = :brandId)
            """)
    Page<Product> searchProducts(
            @Param("search") String search,
            @Param("status") ProductStatus status,
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            @Param("deletedStatus") ProductStatus deletedStatus,
            Pageable pageable
    );

    long countByCategoryIdAndStatusNot(Long categoryId, ProductStatus status);

    long countByBrandIdAndStatusNot(Long brandId, ProductStatus status);

    Page<Product> findByStatusNot(ProductStatus status, Pageable pageable);


    Page<Product> findByCategoryIdAndStatusNot(
            Long categoryId,
            ProductStatus status,
            Pageable pageable);

    Page<Product> findByBrandIdAndStatusNot(
            Long brandId,
            ProductStatus status,
            Pageable pageable);
}