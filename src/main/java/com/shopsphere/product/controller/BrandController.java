package com.shopsphere.product.controller;

import com.shopsphere.product.dto.request.BrandRequestDto;
import com.shopsphere.product.dto.response.BrandResponseDto;
import com.shopsphere.product.service.BrandService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    @PostMapping
    public ApiResponse<BrandResponseDto> createBrand(
            @Valid @RequestBody BrandRequestDto request) {

        return brandService.createBrand(request);
    }

    @PutMapping("/{brandUuid}")
    public ApiResponse<BrandResponseDto> updateBrand(
            @PathVariable String brandUuid,
            @Valid @RequestBody BrandRequestDto request) {

        return brandService.updateBrand(brandUuid, request);
    }

    @GetMapping("/{brandUuid}")
    public ApiResponse<BrandResponseDto> getBrandByUuid(
            @PathVariable String brandUuid) {

        return brandService.getBrandByUuid(brandUuid);
    }

    @GetMapping
    public ApiResponse<Page<BrandResponseDto>> getAllBrands(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return brandService.getAllBrands(pageable);
    }

    @GetMapping("/active")
    public ApiResponse<Page<BrandResponseDto>> getActiveBrands(
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {

        return brandService.getActiveBrands(pageable);
    }

    @PatchMapping("/{brandUuid}/status")
    public ApiResponse<BrandResponseDto> updateBrandStatus(
            @PathVariable String brandUuid,
            @RequestParam boolean active) {

        return brandService.updateBrandStatus(brandUuid, active);
    }

    @DeleteMapping("/{brandUuid}")
    public ApiResponse<Void> deleteBrand(@PathVariable String brandUuid) {

        return brandService.deleteBrand(brandUuid);
    }
}