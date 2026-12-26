package com.shopsphere.product.service.impl;

import com.shopsphere.product.dto.request.CategoryRequestDto;
import com.shopsphere.product.dto.response.CategoryResponseDto;
import com.shopsphere.product.entity.Category;
import com.shopsphere.product.enums.ProductStatus;
import com.shopsphere.product.exception.BusinessException;
import com.shopsphere.product.exception.DuplicateResourceException;
import com.shopsphere.product.exception.ResourceNotFoundException;
import com.shopsphere.product.repository.CategoryRepository;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.service.CategoryService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public ApiResponse<CategoryResponseDto> createCategory(CategoryRequestDto request) {

        if (categoryRepository.existsBySlug(request.getSlug())) {
            throw new DuplicateResourceException("Category slug already exists");
        }

        Category parentCategory = null;

        if (StringUtils.hasText(request.getParentCategoryUuid())) {
            parentCategory = getCategoryEntity(request.getParentCategoryUuid());

            if (!parentCategory.getActive()) {
                throw new BusinessException("Parent category is inactive");
            }
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setSlug(request.getSlug());
        category.setDescription(request.getDescription());
        category.setParentCategory(parentCategory);
        category.setDisplayOrder(request.getDisplayOrder());
        category.setActive(request.getActive() == null ? true : request.getActive());

        Category savedCategory = categoryRepository.save(category);

        return success(2300, "Category created successfully", mapToResponse(savedCategory));
    }

    @Override
    public ApiResponse<CategoryResponseDto> updateCategory(String categoryUuid, CategoryRequestDto request) {

        Category category = getCategoryEntity(categoryUuid);

        if (categoryRepository.existsBySlugAndIdNot(request.getSlug(), category.getId())) {
            throw new DuplicateResourceException("Category slug already exists");
        }

        Category parentCategory = null;

        if (StringUtils.hasText(request.getParentCategoryUuid())) {

            parentCategory = getCategoryEntity(request.getParentCategoryUuid());

            if (parentCategory.getId().equals(category.getId())) {
                throw new BusinessException("Category cannot be its own parent");
            }

            Category ancestor = parentCategory;
            while (ancestor != null) {
                if (ancestor.getId().equals(category.getId())) {
                    throw new BusinessException("Category hierarchy cannot contain a cycle");
                }
                ancestor = ancestor.getParentCategory();
            }

            if (!parentCategory.getActive()) {
                throw new BusinessException("Parent category is inactive");
            }
        }

        category.setName(request.getName());
        category.setSlug(request.getSlug());
        category.setDescription(request.getDescription());
        category.setParentCategory(parentCategory);
        category.setDisplayOrder(request.getDisplayOrder());
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }

        Category updatedCategory = categoryRepository.save(category);

        return success(2301, "Category updated successfully", mapToResponse(updatedCategory));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<CategoryResponseDto> getCategoryByUuid(String categoryUuid) {

        Category category = getCategoryEntity(categoryUuid);

        return success(2302, "Category fetched successfully", mapToResponse(category));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<CategoryResponseDto>> getAllCategories(Pageable pageable) {

        Page<CategoryResponseDto> categories = categoryRepository.findAll(pageable)
                .map(this::mapToResponse);

        return success(2303, "Categories fetched successfully", categories);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<CategoryResponseDto>> getActiveCategories(Pageable pageable) {

        Page<CategoryResponseDto> categories = categoryRepository.findByActiveTrue(pageable)
                .map(this::mapToResponse);

        return success(2304, "Active categories fetched successfully", categories);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<CategoryResponseDto>> getSubCategories(String categoryUuid, Pageable pageable) {

        Category parentCategory = getCategoryEntity(categoryUuid);

        Page<CategoryResponseDto> subCategories =
                categoryRepository.findByParentCategoryId(parentCategory.getId(), pageable)
                        .map(this::mapToResponse);

        return success(2305, "Subcategories fetched successfully", subCategories);
    }

    @Override
    public ApiResponse<CategoryResponseDto> updateCategoryStatus(String categoryUuid, boolean active) {

        Category category = getCategoryEntity(categoryUuid);

        if (!active && categoryRepository.existsByParentCategoryIdAndActiveTrue(category.getId())) {
            throw new BusinessException("Cannot deactivate category because active subcategories exist");
        }

        category.setActive(active);

        Category updatedCategory = categoryRepository.save(category);

        return success(2306, "Category status updated successfully", mapToResponse(updatedCategory));
    }

    @Override
    public ApiResponse<Void> deleteCategory(String categoryUuid) {

        Category category = getCategoryEntity(categoryUuid);

        if (productRepository.countByCategoryIdAndStatusNot(
                category.getId(), ProductStatus.DELETED) > 0) {
            throw new BusinessException("Category cannot be deleted because products are associated with it");
        }

        if (categoryRepository.existsByParentCategoryId(category.getId())) {
            throw new BusinessException("Category cannot be deleted because subcategories are associated with it");
        }

        category.setActive(false);
        categoryRepository.save(category);

        return success(2307, "Category deactivated successfully", null);
    }

    private Category getCategoryEntity(String categoryUuid) {

        return categoryRepository.findByCategoryUuid(categoryUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with UUID: " + categoryUuid));
    }

    private CategoryResponseDto mapToResponse(Category category) {

        return CategoryResponseDto.builder()
                .id(category.getId())
                .categoryUuid(category.getCategoryUuid())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .parentCategoryUuid(
                        category.getParentCategory() != null
                                ? category.getParentCategory().getCategoryUuid()
                                : null)
                .parentCategoryName(
                        category.getParentCategory() != null
                                ? category.getParentCategory().getName()
                                : null)
                .active(category.getActive())
                .displayOrder(category.getDisplayOrder())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    private <T> ApiResponse<T> success(int code, String message, T data) {

        return ApiResponse.<T>builder()
                .success(true)
                .code(code)
                .message(message)
                .data(data)
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}