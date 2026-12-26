package com.shopsphere.product.repository;

import com.shopsphere.product.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCategoryUuid(String categoryUuid);

    boolean existsByCategoryUuid(String categoryUuid);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    List<Category> findByParentCategoryIsNull();

    boolean existsByParentCategoryId(Long parentCategoryId);

    boolean existsByParentCategoryIdAndActiveTrue(Long parentCategoryId);

    Page<Category> findByActiveTrue(Pageable pageable);

    Page<Category> findByParentCategoryId(Long parentCategoryId, Pageable pageable);
}