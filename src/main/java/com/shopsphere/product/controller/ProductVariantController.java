
package com.shopsphere.product.controller;

import com.shopsphere.product.dto.request.ProductVariantRequestDto;
import com.shopsphere.product.dto.response.ProductVariantResponseDto;
import com.shopsphere.product.service.ProductVariantService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductVariantController {

    private final ProductVariantService productVariantService;

    @PostMapping("/products/{productUuid}/variants")
    public ApiResponse<ProductVariantResponseDto> createVariant(
            @PathVariable String productUuid,
            @Valid @RequestBody ProductVariantRequestDto request) {

        return productVariantService.createVariant(productUuid, request);
    }

    @PutMapping("/variants/{variantUuid}")
    public ApiResponse<ProductVariantResponseDto> updateVariant(
            @PathVariable String variantUuid,
            @Valid @RequestBody ProductVariantRequestDto request) {

        return productVariantService.updateVariant(variantUuid, request);
    }

    @GetMapping("/variants/{variantUuid}")
    public ApiResponse<ProductVariantResponseDto> getVariantByUuid(
            @PathVariable String variantUuid) {

        return productVariantService.getVariantByUuid(variantUuid);
    }

    @GetMapping("/products/{productUuid}/variants")
    public ApiResponse<List<ProductVariantResponseDto>> getVariantsByProduct(
            @PathVariable String productUuid) {

        return productVariantService.getVariantsByProduct(productUuid);
    }

    @GetMapping("/products/{productUuid}/variants/active")
    public ApiResponse<List<ProductVariantResponseDto>> getActiveVariantsByProduct(
            @PathVariable String productUuid) {

        return productVariantService.getActiveVariantsByProduct(productUuid);
    }

    @PatchMapping("/variants/{variantUuid}/status")
    public ApiResponse<ProductVariantResponseDto> updateVariantStatus(
            @PathVariable String variantUuid,
            @RequestParam boolean active) {

        return productVariantService.updateVariantStatus(variantUuid, active);
    }

    @DeleteMapping("/variants/{variantUuid}")
    public ApiResponse<Void> deleteVariant(
            @PathVariable String variantUuid) {

        return productVariantService.deleteVariant(variantUuid);
    }
}
