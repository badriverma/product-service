package com.shopsphere.product.controller;

import com.shopsphere.product.dto.request.ProductRequestDto;
import com.shopsphere.product.dto.request.ProductStatusUpdateRequestDto;
import com.shopsphere.product.dto.response.ProductResponseDto;
import com.shopsphere.product.dto.response.ProductStatusHistoryResponseDto;
import com.shopsphere.product.service.ProductService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ApiResponse<ProductResponseDto> createProduct(
            @Valid @RequestBody ProductRequestDto request) {

        return productService.createProduct(request);
    }

    @PutMapping("/{productUuid}")
    public ApiResponse<ProductResponseDto> updateProduct(
            @PathVariable String productUuid,
            @Valid @RequestBody ProductRequestDto request) {

        return productService.updateProduct(productUuid, request);
    }

    @GetMapping("/{productUuid}")
    public ApiResponse<ProductResponseDto> getProductByUuid(
            @PathVariable String productUuid) {

        return productService.getProductByUuid(productUuid);
    }

    @GetMapping
    public ApiResponse<Page<ProductResponseDto>> getAllProducts(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return productService.getAllProducts(pageable);
    }

    @GetMapping("/search")
    public ApiResponse<Page<ProductResponseDto>> searchProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String categoryUuid,
            @RequestParam(required = false) String brandUuid,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return productService.searchProducts(
                search, status, categoryUuid, brandUuid, pageable);
    }

    @GetMapping("/featured")
    public ApiResponse<Page<ProductResponseDto>> getFeaturedProducts(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return productService.getFeaturedProducts(pageable);
    }

    @GetMapping("/category/{categoryUuid}")
    public ApiResponse<Page<ProductResponseDto>> getProductsByCategory(
            @PathVariable String categoryUuid,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return productService.getProductsByCategory(categoryUuid, pageable);
    }

    @GetMapping("/brand/{brandUuid}")
    public ApiResponse<Page<ProductResponseDto>> getProductsByBrand(
            @PathVariable String brandUuid,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return productService.getProductsByBrand(brandUuid, pageable);
    }

    @PatchMapping("/{productUuid}/status")
    public ApiResponse<ProductResponseDto> updateProductStatus(
            @PathVariable String productUuid,
            @Valid @RequestBody ProductStatusUpdateRequestDto request) {

        return productService.updateProductStatus(productUuid, request);
    }

    @DeleteMapping("/{productUuid}")
    public ApiResponse<Void> deleteProduct(@PathVariable String productUuid) {

        return productService.deleteProduct(productUuid);
    }

    @GetMapping("/{productUuid}/status-history")
    public ApiResponse<Page<ProductStatusHistoryResponseDto>> getProductStatusHistory(
            @PathVariable String productUuid,
            @PageableDefault(size = 10, sort = "changedAt") Pageable pageable) {

        return productService.getProductStatusHistory(productUuid, pageable);
    }
}