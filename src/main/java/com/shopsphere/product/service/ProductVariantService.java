
package com.shopsphere.product.service;

import com.shopsphere.product.dto.request.ProductVariantRequestDto;
import com.shopsphere.product.dto.response.ProductVariantResponseDto;
import com.shopsphere.product.util.ApiResponse;

import java.util.List;

public interface ProductVariantService {

    ApiResponse<ProductVariantResponseDto> createVariant(
            String productUuid,
            ProductVariantRequestDto request);

    ApiResponse<ProductVariantResponseDto> updateVariant(
            String variantUuid,
            ProductVariantRequestDto request);

    ApiResponse<ProductVariantResponseDto> getVariantByUuid(String variantUuid);

    ApiResponse<List<ProductVariantResponseDto>> getVariantsByProduct(
            String productUuid);

    ApiResponse<List<ProductVariantResponseDto>> getActiveVariantsByProduct(
            String productUuid);

    ApiResponse<ProductVariantResponseDto> updateVariantStatus(
            String variantUuid,
            boolean active);

    ApiResponse<Void> deleteVariant(String variantUuid);
}
