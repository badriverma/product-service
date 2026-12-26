package com.shopsphere.product.service;

import com.shopsphere.product.dto.request.BrandRequestDto;
import com.shopsphere.product.dto.response.BrandResponseDto;
import com.shopsphere.product.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BrandService {

    ApiResponse<BrandResponseDto> createBrand(BrandRequestDto request);

    ApiResponse<BrandResponseDto> updateBrand(String brandUuid, BrandRequestDto request);

    ApiResponse<BrandResponseDto> getBrandByUuid(String brandUuid);

    ApiResponse<Page<BrandResponseDto>> getAllBrands(Pageable pageable);

    ApiResponse<Page<BrandResponseDto>> getActiveBrands(Pageable pageable);

    ApiResponse<BrandResponseDto> updateBrandStatus(String brandUuid, boolean active);

    ApiResponse<Void> deleteBrand(String brandUuid);
}