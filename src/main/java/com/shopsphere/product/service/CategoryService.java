package com.shopsphere.product.service;

import com.shopsphere.product.dto.request.CategoryRequestDto;
import com.shopsphere.product.dto.response.CategoryResponseDto;
import com.shopsphere.product.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService {

    ApiResponse<CategoryResponseDto> createCategory(CategoryRequestDto request);

    ApiResponse<CategoryResponseDto> updateCategory(String categoryUuid, CategoryRequestDto request);

    ApiResponse<CategoryResponseDto> getCategoryByUuid(String categoryUuid);

    ApiResponse<Page<CategoryResponseDto>> getAllCategories(Pageable pageable);

    ApiResponse<Page<CategoryResponseDto>> getActiveCategories(Pageable pageable);

    ApiResponse<Page<CategoryResponseDto>> getSubCategories(String categoryUuid, Pageable pageable);

    ApiResponse<CategoryResponseDto> updateCategoryStatus(String categoryUuid, boolean active);

    ApiResponse<Void> deleteCategory(String categoryUuid);
}