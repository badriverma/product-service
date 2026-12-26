package com.shopsphere.product.service.impl;

import com.shopsphere.product.dto.request.BrandRequestDto;
import com.shopsphere.product.dto.response.BrandResponseDto;
import com.shopsphere.product.entity.Brand;
import com.shopsphere.product.enums.ProductStatus;
import com.shopsphere.product.exception.BusinessException;
import com.shopsphere.product.exception.DuplicateResourceException;
import com.shopsphere.product.exception.ResourceNotFoundException;
import com.shopsphere.product.repository.BrandRepository;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.service.BrandService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    @Override
    public ApiResponse<BrandResponseDto> createBrand(BrandRequestDto request) {

        if (brandRepository.existsBySlug(request.getSlug())) {
            throw new DuplicateResourceException("Brand slug already exists");
        }

        if (brandRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Brand name already exists");
        }

        Brand brand = new Brand();
        brand.setName(request.getName());
        brand.setSlug(request.getSlug());
        brand.setDescription(request.getDescription());
        brand.setLogoUrl(request.getLogoUrl());
        brand.setActive(request.getActive() == null ? true : request.getActive());

        Brand savedBrand = brandRepository.save(brand);

        return success(2310, "Brand created successfully", mapToResponse(savedBrand));
    }

    @Override
    public ApiResponse<BrandResponseDto> updateBrand(String brandUuid, BrandRequestDto request) {

        Brand brand = getBrandEntity(brandUuid);

        if (brandRepository.existsBySlugAndIdNot(request.getSlug(), brand.getId())) {
            throw new DuplicateResourceException("Brand slug already exists");
        }

        if (brandRepository.existsByNameIgnoreCase(request.getName())
                && !brand.getName().equalsIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Brand name already exists");
        }

        brand.setName(request.getName());
        brand.setSlug(request.getSlug());
        brand.setDescription(request.getDescription());
        brand.setLogoUrl(request.getLogoUrl());
        if (request.getActive() != null) {
            brand.setActive(request.getActive());
        }

        Brand updatedBrand = brandRepository.save(brand);

        return success(2311, "Brand updated successfully", mapToResponse(updatedBrand));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<BrandResponseDto> getBrandByUuid(String brandUuid) {

        Brand brand = getBrandEntity(brandUuid);

        return success(2312, "Brand fetched successfully", mapToResponse(brand));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<BrandResponseDto>> getAllBrands(Pageable pageable) {

        Page<BrandResponseDto> brands = brandRepository.findAll(pageable)
                .map(this::mapToResponse);

        return success(2313, "Brands fetched successfully", brands);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<BrandResponseDto>> getActiveBrands(Pageable pageable) {

        Page<BrandResponseDto> brands = brandRepository.findByActiveTrue(pageable)
                .map(this::mapToResponse);

        return success(2314, "Active brands fetched successfully", brands);
    }

    @Override
    public ApiResponse<BrandResponseDto> updateBrandStatus(String brandUuid, boolean active) {

        Brand brand = getBrandEntity(brandUuid);

        brand.setActive(active);

        Brand updatedBrand = brandRepository.save(brand);

        return success(2315, "Brand status updated successfully", mapToResponse(updatedBrand));
    }

    @Override
    public ApiResponse<Void> deleteBrand(String brandUuid) {

        Brand brand = getBrandEntity(brandUuid);

        if (productRepository.countByBrandIdAndStatusNot(
                brand.getId(), ProductStatus.DELETED) > 0) {
            throw new BusinessException("Brand cannot be deleted because products are associated with it");
        }

        brand.setActive(false);
        brandRepository.save(brand);

        return success(2316, "Brand deactivated successfully", null);
    }

    private Brand getBrandEntity(String brandUuid) {

        return brandRepository.findByBrandUuid(brandUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Brand not found with UUID: " + brandUuid));
    }

    private BrandResponseDto mapToResponse(Brand brand) {

        return BrandResponseDto.builder()
                .id(brand.getId())
                .brandUuid(brand.getBrandUuid())
                .name(brand.getName())
                .slug(brand.getSlug())
                .description(brand.getDescription())
                .logoUrl(brand.getLogoUrl())
                .active(brand.getActive())
                .createdAt(brand.getCreatedAt())
                .updatedAt(brand.getUpdatedAt())
                .build();
    }

    private <T> ApiResponse<T> success(int code, String message, T data) {

        return ApiResponse.<T>builder()
                .success(true)
                .code(code)
                .message(message)
                .data(data)
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}