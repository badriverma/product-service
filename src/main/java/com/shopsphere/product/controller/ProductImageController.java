
package com.shopsphere.product.controller;

import com.shopsphere.product.dto.request.ProductImageRequestDto;
import com.shopsphere.product.dto.response.ProductImageResponseDto;
import com.shopsphere.product.service.ProductImageService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageService productImageService;

    @PostMapping("/products/{productUuid}/images")
    public ApiResponse<ProductImageResponseDto> addProductImage(
            @PathVariable String productUuid,
            @Valid @RequestBody ProductImageRequestDto request) {

        return productImageService.addProductImage(productUuid, request);
    }

    @PutMapping("/images/{imageId}")
    public ApiResponse<ProductImageResponseDto> updateProductImage(
            @PathVariable Long imageId,
            @Valid @RequestBody ProductImageRequestDto request) {

        return productImageService.updateProductImage(imageId, request);
    }

    @GetMapping("/images/{imageId}")
    public ApiResponse<ProductImageResponseDto> getProductImage(@PathVariable Long imageId) {
        return productImageService.getProductImage(imageId);
    }

    @GetMapping("/products/{productUuid}/images")
    public ApiResponse<List<ProductImageResponseDto>> getProductImages(
            @PathVariable String productUuid) {

        return productImageService.getProductImages(productUuid);
    }

    @PatchMapping("/images/{imageId}/primary")
    public ApiResponse<ProductImageResponseDto> setPrimaryImage(
            @PathVariable Long imageId) {

        return productImageService.setPrimaryImage(imageId);
    }
    
    @DeleteMapping("/images/{imageId}")
    public ApiResponse<Void> deleteProductImage(
            @PathVariable Long imageId) {

        return productImageService.deleteProductImage(imageId);
    }
}
