package com.shopsphere.product.repository;

import com.shopsphere.product.entity.Brand;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    Optional<Brand> findByBrandUuid(String brandUuid);

    boolean existsByBrandUuid(String brandUuid);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    Page<Brand> findByActiveTrue(Pageable pageable);
    boolean existsByNameIgnoreCase(String name);
}