package com.shopsphere.product.controller;

import com.shopsphere.product.dto.request.CategoryRequestDto;
import com.shopsphere.product.dto.response.CategoryResponseDto;
import com.shopsphere.product.service.CategoryService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ApiResponse<CategoryResponseDto> createCategory(
            @Valid @RequestBody CategoryRequestDto request) {

        return categoryService.createCategory(request);
    }

    @PutMapping("/{categoryUuid}")
    public ApiResponse<CategoryResponseDto> updateCategory(
            @PathVariable String categoryUuid,
            @Valid @RequestBody CategoryRequestDto request) {

        return categoryService.updateCategory(categoryUuid, request);
    }

    @GetMapping("/{categoryUuid}")
    public ApiResponse<CategoryResponseDto> getCategoryByUuid(
            @PathVariable String categoryUuid) {

        return categoryService.getCategoryByUuid(categoryUuid);
    }

    @GetMapping
    public ApiResponse<Page<CategoryResponseDto>> getAllCategories(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return categoryService.getAllCategories(pageable);
    }

    @GetMapping("/active")
    public ApiResponse<Page<CategoryResponseDto>> getActiveCategories(
            @PageableDefault(size = 10, sort = "displayOrder") Pageable pageable) {

        return categoryService.getActiveCategories(pageable);
    }

    @GetMapping("/{categoryUuid}/subcategories")
    public ApiResponse<Page<CategoryResponseDto>> getSubCategories(
            @PathVariable String categoryUuid,
            @PageableDefault(size = 10, sort = "displayOrder") Pageable pageable) {

        return categoryService.getSubCategories(categoryUuid, pageable);
    }

    @PatchMapping("/{categoryUuid}/status")
    public ApiResponse<CategoryResponseDto> updateCategoryStatus(
            @PathVariable String categoryUuid,
            @RequestParam boolean active) {

        return categoryService.updateCategoryStatus(categoryUuid, active);
    }

    @DeleteMapping("/{categoryUuid}")
    public ApiResponse<Void> deleteCategory(@PathVariable String categoryUuid) {

        return categoryService.deleteCategory(categoryUuid);
    }
}