package com.shopsphere.product.service;

import com.shopsphere.product.dto.request.ProductRequestDto;
import com.shopsphere.product.dto.request.ProductStatusUpdateRequestDto;
import com.shopsphere.product.dto.response.ProductResponseDto;
import com.shopsphere.product.dto.response.ProductStatusHistoryResponseDto;
import com.shopsphere.product.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ApiResponse<ProductResponseDto> createProduct(ProductRequestDto request);

    ApiResponse<ProductResponseDto> updateProduct(String productUuid, ProductRequestDto request);

    ApiResponse<ProductResponseDto> getProductByUuid(String productUuid);

    ApiResponse<Page<ProductResponseDto>> getAllProducts(Pageable pageable);

    ApiResponse<Page<ProductResponseDto>> searchProducts(
            String search,
            String status,
            String categoryUuid,
            String brandUuid,
            Pageable pageable);

    ApiResponse<Page<ProductResponseDto>> getFeaturedProducts(Pageable pageable);

    ApiResponse<Page<ProductResponseDto>> getProductsByCategory(
            String categoryUuid,
            Pageable pageable);

    ApiResponse<Page<ProductResponseDto>> getProductsByBrand(
            String brandUuid,
            Pageable pageable);

    ApiResponse<ProductResponseDto> updateProductStatus(
            String productUuid,
            ProductStatusUpdateRequestDto request);

    ApiResponse<Void> deleteProduct(String productUuid);

    ApiResponse<Page<ProductStatusHistoryResponseDto>> getProductStatusHistory(
            String productUuid,
            Pageable pageable);
}