
package com.shopsphere.product.service.impl;

import com.shopsphere.product.dto.request.ProductVariantRequestDto;
import com.shopsphere.product.dto.response.ProductVariantResponseDto;
import com.shopsphere.product.entity.Product;
import com.shopsphere.product.entity.ProductVariant;
import com.shopsphere.product.enums.ProductStatus;
import com.shopsphere.product.exception.BusinessException;
import com.shopsphere.product.exception.DuplicateResourceException;
import com.shopsphere.product.exception.ResourceNotFoundException;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.repository.ProductVariantRepository;
import com.shopsphere.product.service.ProductVariantService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductVariantServiceImpl implements ProductVariantService {

    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;

    @Override
    public ApiResponse<ProductVariantResponseDto> createVariant(
            String productUuid,
            ProductVariantRequestDto request) {

        Product product = getProduct(productUuid);

        if (product.getStatus() != ProductStatus.ACTIVE
                && product.getStatus() != ProductStatus.DRAFT) {
            throw new BusinessException(
                    "Variants cannot be added to an inactive product");
        }

        if (productVariantRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("SKU already exists");
        }

        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setSku(request.getSku());
        variant.setVariantName(request.getVariantName());
        variant.setColor(request.getColor());
        variant.setSize(request.getSize());
        variant.setBarcode(request.getBarcode());
        variant.setWeight(request.getWeight());
        variant.setWeightUnit(request.getWeightUnit());
        variant.setActive(request.getActive() == null ? true : request.getActive());

        ProductVariant savedVariant = productVariantRepository.save(variant);

        return success(
                2330,
                "Product variant created successfully",
                mapToResponse(savedVariant)
        );
    }

    @Override
    public ApiResponse<ProductVariantResponseDto> updateVariant(
            String variantUuid,
            ProductVariantRequestDto request) {

        ProductVariant variant = getVariant(variantUuid);

        if (!variant.getActive()) {
            throw new BusinessException("Inactive variant cannot be updated");
        }

        if (productVariantRepository.existsBySkuAndIdNot(
                request.getSku(), variant.getId())) {
            throw new DuplicateResourceException("SKU already exists");
        }

        variant.setSku(request.getSku());
        variant.setVariantName(request.getVariantName());
        variant.setColor(request.getColor());
        variant.setSize(request.getSize());
        variant.setBarcode(request.getBarcode());
        variant.setWeight(request.getWeight());
        variant.setWeightUnit(request.getWeightUnit());
        if (request.getActive() != null) {
            if (request.getActive() && variant.getProduct().getStatus() != ProductStatus.ACTIVE
                    && variant.getProduct().getStatus() != ProductStatus.DRAFT) {
                throw new BusinessException("Cannot activate variant for an inactive product");
            }
            variant.setActive(request.getActive());
        }

        ProductVariant updatedVariant = productVariantRepository.save(variant);

        return success(
                2331,
                "Product variant updated successfully",
                mapToResponse(updatedVariant)
        );
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<ProductVariantResponseDto> getVariantByUuid(
            String variantUuid) {

        ProductVariant variant = getVariant(variantUuid);

        return success(
                2332,
                "Product variant fetched successfully",
                mapToResponse(variant)
        );
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<List<ProductVariantResponseDto>> getVariantsByProduct(
            String productUuid) {

        Product product = getProduct(productUuid);

        List<ProductVariantResponseDto> variants =
                productVariantRepository.findByProductId(product.getId())
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return success(
                2333,
                "Product variants fetched successfully",
                variants
        );
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<List<ProductVariantResponseDto>> getActiveVariantsByProduct(
            String productUuid) {

        Product product = getProduct(productUuid);

        List<ProductVariantResponseDto> variants =
                productVariantRepository.findByProductIdAndActiveTrue(product.getId())
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return success(
                2333,
                "Active product variants fetched successfully",
                variants
        );
    }

    @Override
    public ApiResponse<ProductVariantResponseDto> updateVariantStatus(
            String variantUuid,
            boolean active) {

        ProductVariant variant = getVariant(variantUuid);

        if (active && variant.getProduct().getStatus() != ProductStatus.ACTIVE
                && variant.getProduct().getStatus() != ProductStatus.DRAFT) {
            throw new BusinessException(
                    "Cannot activate variant for an inactive product");
        }

        variant.setActive(active);

        ProductVariant updatedVariant = productVariantRepository.save(variant);

        return success(
                2334,
                "Product variant status updated successfully",
                mapToResponse(updatedVariant)
        );
    }

    @Override
    public ApiResponse<Void> deleteVariant(String variantUuid) {

        ProductVariant variant = getVariant(variantUuid);

        if (!variant.getActive()) {
            throw new BusinessException("Variant is already inactive");
        }

        variant.setActive(false);
        productVariantRepository.save(variant);

        return success(
                2335,
                "Product variant deactivated successfully",
                null
        );
    }

    private Product getProduct(String productUuid) {

        Product product = productRepository.findByProductUuid(productUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with UUID: " + productUuid));

        if (product.getStatus() == ProductStatus.DELETED) {
            throw new ResourceNotFoundException("Product not found");
        }

        return product;
    }

    private ProductVariant getVariant(String variantUuid) {

        return productVariantRepository.findByVariantUuid(variantUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product variant not found with UUID: " + variantUuid));
    }

    private ProductVariantResponseDto mapToResponse(ProductVariant variant) {

        return ProductVariantResponseDto.builder()
                .id(variant.getId())
                .variantUuid(variant.getVariantUuid())
                .productUuid(variant.getProduct().getProductUuid())
                .productName(variant.getProduct().getName())
                .sku(variant.getSku())
                .variantName(variant.getVariantName())
                .color(variant.getColor())
                .size(variant.getSize())
                .barcode(variant.getBarcode())
                .weight(variant.getWeight())
                .weightUnit(variant.getWeightUnit())
                .active(variant.getActive())
                .createdAt(variant.getCreatedAt())
                .updatedAt(variant.getUpdatedAt())
                .build();
    }

    private <T> ApiResponse<T> success(
            int code,
            String message,
            T data) {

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
