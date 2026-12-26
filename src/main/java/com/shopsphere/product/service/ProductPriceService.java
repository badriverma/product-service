package com.shopsphere.product.service;
import com.shopsphere.product.dto.request.ProductPriceRequestDto;
import com.shopsphere.product.dto.response.ProductPriceResponseDto;
import com.shopsphere.product.util.ApiResponse;
import java.util.List;
public interface ProductPriceService {
 ApiResponse<ProductPriceResponseDto> addProductPrice(String productUuid, ProductPriceRequestDto request);
 ApiResponse<ProductPriceResponseDto> addVariantPrice(String variantUuid, ProductPriceRequestDto request);
 ApiResponse<ProductPriceResponseDto> updatePrice(Long priceId, ProductPriceRequestDto request);
 ApiResponse<ProductPriceResponseDto> getPrice(Long priceId);
 ApiResponse<List<ProductPriceResponseDto>> getProductPrices(String productUuid);
 ApiResponse<List<ProductPriceResponseDto>> getVariantPrices(String variantUuid);
 ApiResponse<ProductPriceResponseDto> getCurrentProductPrice(String productUuid);
 ApiResponse<ProductPriceResponseDto> getCurrentVariantPrice(String variantUuid);
}
