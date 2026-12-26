
package com.shopsphere.product.service.impl;

import com.shopsphere.product.dto.request.ProductImageRequestDto;
import com.shopsphere.product.dto.response.ProductImageResponseDto;
import com.shopsphere.product.entity.Product;
import com.shopsphere.product.entity.ProductImage;
import com.shopsphere.product.entity.ProductVariant;
import com.shopsphere.product.enums.ProductStatus;
import com.shopsphere.product.exception.BusinessException;
import com.shopsphere.product.exception.ResourceNotFoundException;
import com.shopsphere.product.repository.ProductImageRepository;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.repository.ProductVariantRepository;
import com.shopsphere.product.service.ProductImageService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;

    @Override
    public ApiResponse<ProductImageResponseDto> addProductImage(
            String productUuid,
            ProductImageRequestDto request) {

        Product product = getProduct(productUuid);
        validateProductStatus(product);

        ProductVariant variant = getVariantIfProvided(
                product, request.getVariantUuid());

        ProductImage image = new ProductImage();
        image.setProduct(product);
        image.setVariant(variant);
        image.setImageUrl(request.getImageUrl());
        image.setAltText(request.getAltText());
        image.setDisplayOrder(request.getDisplayOrder());
        image.setPrimaryImage(false);

        if (Boolean.TRUE.equals(request.getPrimaryImage())) {
            setPrimaryImageForScope(product.getId(),
                    variant != null ? variant.getId() : null);
            image.setPrimaryImage(true);
        }

        ProductImage savedImage = productImageRepository.save(image);

        return success(
                2340,
                "Product image added successfully",
                mapToResponse(savedImage)
        );
    }

    @Override
    public ApiResponse<ProductImageResponseDto> updateProductImage(
            Long imageId,
            ProductImageRequestDto request) {

        ProductImage image = getImage(imageId);

        validateProductStatus(image.getProduct());

        ProductVariant variant = getVariantIfProvided(
                image.getProduct(), request.getVariantUuid());

        boolean scopeChanged = !sameVariant(
                image.getVariant(), variant);

        if (Boolean.TRUE.equals(request.getPrimaryImage())
                || (scopeChanged && Boolean.TRUE.equals(image.getPrimaryImage()))) {
            setPrimaryImageForScope(
                    image.getProduct().getId(),
                    variant != null ? variant.getId() : null);
        }

        image.setVariant(variant);
        image.setImageUrl(request.getImageUrl());
        image.setAltText(request.getAltText());
        image.setDisplayOrder(request.getDisplayOrder());
        if (request.getPrimaryImage() != null) {
            image.setPrimaryImage(request.getPrimaryImage());
        }

        ProductImage updatedImage = productImageRepository.save(image);

        return success(
                2341,
                "Product image updated successfully",
                mapToResponse(updatedImage)
        );
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<List<ProductImageResponseDto>> getProductImages(
            String productUuid) {

        Product product = getProduct(productUuid);

        List<ProductImageResponseDto> images =
                productImageRepository
                        .findByProductIdOrderByDisplayOrderAsc(product.getId())
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return success(
                2342,
                "Product images fetched successfully",
                images
        );
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<ProductImageResponseDto> getProductImage(Long imageId) {
        ProductImage image = getImage(imageId);
        validateProductStatus(image.getProduct());
        return success(2345, "Product image fetched successfully", mapToResponse(image));
    }

    @Override
    public ApiResponse<ProductImageResponseDto> setPrimaryImage(Long imageId) {

        ProductImage image = getImage(imageId);

        validateProductStatus(image.getProduct());

        if (image.getVariant() != null && !Boolean.TRUE.equals(image.getVariant().getActive())) {
            throw new BusinessException(
                    "Cannot set primary image for an inactive variant");
        }

        setPrimaryImageForScope(
                image.getProduct().getId(),
                image.getVariant() != null
                        ? image.getVariant().getId()
                        : null
        );

        image.setPrimaryImage(true);

        ProductImage updatedImage = productImageRepository.save(image);

        return success(
                2343,
                "Primary image updated successfully",
                mapToResponse(updatedImage)
        );
    }

    @Override
    public ApiResponse<Void> deleteProductImage(Long imageId) {

        ProductImage image = getImage(imageId);

        Long productId = image.getProduct().getId();
        Long variantId = image.getVariant() == null ? null : image.getVariant().getId();
        boolean wasPrimary = Boolean.TRUE.equals(image.getPrimaryImage());
        productImageRepository.delete(image);

        if (wasPrimary) {
            productImageRepository.findByProductIdOrderByDisplayOrderAsc(productId).stream()
                    .filter(candidate -> sameId(candidate.getVariant() == null ? null : candidate.getVariant().getId(), variantId))
                    .findFirst()
                    .ifPresent(candidate -> {
                        candidate.setPrimaryImage(true);
                        productImageRepository.save(candidate);
                    });
        }

        return success(2344, "Product image deleted successfully", null);
    }

    private Product getProduct(String productUuid) {

        return productRepository.findByProductUuid(productUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with UUID: " + productUuid));
    }

    private ProductImage getImage(Long imageId) {

        return productImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product image not found with ID: " + imageId));
    }

    private ProductVariant getVariantIfProvided(
            Product product,
            String variantUuid) {

        if (variantUuid == null || variantUuid.isBlank()) {
            return null;
        }

        ProductVariant variant = productVariantRepository
                .findByVariantUuid(variantUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product variant not found"));

        if (!variant.getProduct().getId().equals(product.getId())) {
            throw new BusinessException(
                    "Variant does not belong to this product");
        }

        if (!Boolean.TRUE.equals(variant.getActive())) {
            throw new BusinessException(
                    "Cannot add image to an inactive variant");
        }

        return variant;
    }

    private void validateProductStatus(Product product) {

        if (product.getStatus() == ProductStatus.DELETED) {
            throw new ResourceNotFoundException("Product not found");
        }
    }

    private void setPrimaryImageForScope(
            Long productId,
            Long variantId) {

        List<ProductImage> images =
                productImageRepository
                        .findByProductIdOrderByDisplayOrderAsc(productId);

        for (ProductImage existingImage : images) {

            Long existingVariantId = existingImage.getVariant() != null
                    ? existingImage.getVariant().getId()
                    : null;

            if (sameId(existingVariantId, variantId)
                    && existingImage.getPrimaryImage()) {

                existingImage.setPrimaryImage(false);
                productImageRepository.save(existingImage);
            }
        }
    }

    private boolean sameVariant(
            ProductVariant first,
            ProductVariant second) {

        Long firstId = first != null ? first.getId() : null;
        Long secondId = second != null ? second.getId() : null;

        return sameId(firstId, secondId);
    }

    private boolean sameId(Long first, Long second) {

        if (first == null) {
            return second == null;
        }

        return first.equals(second);
    }

    private ProductImageResponseDto mapToResponse(ProductImage image) {

        return ProductImageResponseDto.builder()
                .id(image.getId())
                .productUuid(image.getProduct().getProductUuid())
                .variantUuid(image.getVariant() != null
                        ? image.getVariant().getVariantUuid()
                        : null)
                .imageUrl(image.getImageUrl())
                .altText(image.getAltText())
                .displayOrder(image.getDisplayOrder())
                .primaryImage(image.getPrimaryImage())
                .createdAt(image.getCreatedAt())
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
