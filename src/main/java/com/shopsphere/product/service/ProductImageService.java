
package com.shopsphere.product.service;

import com.shopsphere.product.dto.request.ProductImageRequestDto;
import com.shopsphere.product.dto.response.ProductImageResponseDto;
import com.shopsphere.product.util.ApiResponse;

import java.util.List;

public interface ProductImageService {

    ApiResponse<ProductImageResponseDto> addProductImage(
            String productUuid,
            ProductImageRequestDto request);

    ApiResponse<ProductImageResponseDto> updateProductImage(
            Long imageId,
            ProductImageRequestDto request);

    ApiResponse<List<ProductImageResponseDto>> getProductImages(
            String productUuid);

    ApiResponse<ProductImageResponseDto> getProductImage(Long imageId);

    ApiResponse<ProductImageResponseDto> setPrimaryImage(Long imageId);

    ApiResponse<Void> deleteProductImage(Long imageId);
}
