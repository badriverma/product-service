package com.shopsphere.product.service.impl;

import com.shopsphere.product.dto.request.ProductRequestDto;
import com.shopsphere.product.dto.request.ProductStatusUpdateRequestDto;
import com.shopsphere.product.dto.response.ProductResponseDto;
import com.shopsphere.product.dto.response.ProductStatusHistoryResponseDto;
import com.shopsphere.product.entity.Brand;
import com.shopsphere.product.entity.Category;
import com.shopsphere.product.entity.Product;
import com.shopsphere.product.entity.ProductStatusHistory;
import com.shopsphere.product.enums.ProductStatus;
import com.shopsphere.product.exception.BusinessException;
import com.shopsphere.product.exception.DuplicateResourceException;
import com.shopsphere.product.exception.ResourceNotFoundException;
import com.shopsphere.product.repository.BrandRepository;
import com.shopsphere.product.repository.CategoryRepository;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.repository.ProductStatusHistoryRepository;
import com.shopsphere.product.service.ProductService;
import com.shopsphere.product.util.ApiResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductStatusHistoryRepository productStatusHistoryRepository;

    @Override
    public ApiResponse<ProductResponseDto> createProduct(ProductRequestDto request) {

        if (productRepository.existsByProductCode(request.getProductCode())) {
            throw new DuplicateResourceException("Product code already exists");
        }

        if (productRepository.existsBySlug(request.getSlug())) {
            throw new DuplicateResourceException("Product slug already exists");
        }

        Category category = categoryRepository.findByCategoryUuid(request.getCategoryUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getActive()) {
            throw new BusinessException("Cannot create product under inactive category");
        }

        Brand brand = null;

        if (StringUtils.hasText(request.getBrandUuid())) {
            brand = brandRepository.findByBrandUuid(request.getBrandUuid())
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));

            if (!brand.getActive()) {
                throw new BusinessException("Cannot create product under inactive brand");
            }
        }

        Product product = new Product();
        product.setProductCode(request.getProductCode());
        product.setName(request.getName());
        product.setSlug(request.getSlug());
        product.setShortDescription(request.getShortDescription());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setBrand(brand);
        product.setTaxPercentage(request.getTaxPercentage());
        product.setFeatured(request.getFeatured() == null ? false : request.getFeatured());
        product.setStatus(ProductStatus.DRAFT);
        product.setCreatedBy(request.getCreatedBy());

        Product savedProduct = productRepository.save(product);

        ProductStatusHistory initialHistory = new ProductStatusHistory();
        initialHistory.setProduct(savedProduct);
        initialHistory.setPreviousStatus(null);
        initialHistory.setNewStatus(ProductStatus.DRAFT);
        initialHistory.setChangedBy(request.getCreatedBy());
        initialHistory.setReason("Product created");
        productStatusHistoryRepository.save(initialHistory);

        return success(2320, "Product created successfully", mapToResponse(savedProduct));
    }

    @Override
    public ApiResponse<ProductResponseDto> updateProduct(
            String productUuid,
            ProductRequestDto request) {

        Product product = getProductEntity(productUuid);

        if (product.getStatus() == ProductStatus.DELETED) {
            throw new BusinessException("Deleted product cannot be updated");
        }

        if (productRepository.existsByProductCodeAndIdNot(
                request.getProductCode(), product.getId())) {
            throw new DuplicateResourceException("Product code already exists");
        }

        if (productRepository.existsBySlugAndIdNot(
                request.getSlug(), product.getId())) {
            throw new DuplicateResourceException("Product slug already exists");
        }

        Category category = categoryRepository.findByCategoryUuid(request.getCategoryUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getActive()) {
            throw new BusinessException("Cannot assign product to inactive category");
        }

        Brand brand = null;

        if (StringUtils.hasText(request.getBrandUuid())) {
            brand = brandRepository.findByBrandUuid(request.getBrandUuid())
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));

            if (!brand.getActive()) {
                throw new BusinessException("Cannot assign product to inactive brand");
            }
        }

        product.setProductCode(request.getProductCode());
        product.setName(request.getName());
        product.setSlug(request.getSlug());
        product.setShortDescription(request.getShortDescription());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setBrand(brand);
        product.setTaxPercentage(request.getTaxPercentage());
        if (request.getFeatured() != null) {
            product.setFeatured(request.getFeatured());
        }
        product.setUpdatedBy(request.getCreatedBy());

        Product updatedProduct = productRepository.save(product);

        return success(2321, "Product updated successfully", mapToResponse(updatedProduct));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<ProductResponseDto> getProductByUuid(String productUuid) {

        Product product = getProductEntity(productUuid);

        if (product.getStatus() == ProductStatus.DELETED) {
            throw new ResourceNotFoundException("Product not found");
        }

        return success(2322, "Product fetched successfully", mapToResponse(product));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<ProductResponseDto>> getAllProducts(Pageable pageable) {

        Page<ProductResponseDto> products = productRepository
                .findByStatusNot(ProductStatus.DELETED, pageable)
                .map(this::mapToResponse);

        return success(2323, "Products fetched successfully", products);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<ProductResponseDto>> searchProducts(
            String search,
            String status,
            String categoryUuid,
            String brandUuid,
            Pageable pageable) {

        ProductStatus productStatus = null;
        Long categoryId = null;
        Long brandId = null;

        if (StringUtils.hasText(status)) {
            try {
                productStatus = ProductStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException exception) {
                throw new BusinessException("Invalid product status: " + status);
            }

            if (productStatus == ProductStatus.DELETED) {
                throw new BusinessException("Deleted products cannot be searched");
            }
        }

        if (StringUtils.hasText(categoryUuid)) {
            categoryId = categoryRepository.findByCategoryUuid(categoryUuid)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"))
                    .getId();
        }

        if (StringUtils.hasText(brandUuid)) {
            brandId = brandRepository.findByBrandUuid(brandUuid)
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found"))
                    .getId();
        }

        Page<ProductResponseDto> products = productRepository.searchProducts(
                search,
                productStatus,
                categoryId,
                brandId,
                ProductStatus.DELETED,
                pageable
        ).map(this::mapToResponse);

        return success(2324, "Products searched successfully", products);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<ProductResponseDto>> getFeaturedProducts(Pageable pageable) {

        Page<ProductResponseDto> products = productRepository
                .findByFeaturedTrueAndStatus(ProductStatus.ACTIVE, pageable)
                .map(this::mapToResponse);

        return success(2325, "Featured products fetched successfully", products);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<ProductResponseDto>> getProductsByCategory(
            String categoryUuid,
            Pageable pageable) {

        Category category = categoryRepository.findByCategoryUuid(categoryUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Page<ProductResponseDto> products = productRepository
                .findByCategoryIdAndStatusNot(category.getId(), ProductStatus.DELETED, pageable)
                .map(this::mapToResponse);

        return success(2326, "Category products fetched successfully", products);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<ProductResponseDto>> getProductsByBrand(
            String brandUuid,
            Pageable pageable) {

        Brand brand = brandRepository.findByBrandUuid(brandUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));

        Page<ProductResponseDto> products = productRepository
                .findByBrandIdAndStatusNot(brand.getId(), ProductStatus.DELETED, pageable)
                .map(this::mapToResponse);

        return success(2327, "Brand products fetched successfully", products);
    }

    @Override
    public ApiResponse<ProductResponseDto> updateProductStatus(
            String productUuid,
            ProductStatusUpdateRequestDto request) {

        Product product = getProductEntity(productUuid);

        if (product.getStatus() == ProductStatus.DELETED) {
            throw new BusinessException("Deleted product status cannot be changed");
        }

        ProductStatus newStatus = request.getStatus();

        if (newStatus == ProductStatus.DELETED) {
            throw new BusinessException("Use delete product API to delete a product");
        }

        ProductStatus previousStatus = product.getStatus();

        if (previousStatus == newStatus) {
            throw new BusinessException("Product already has the requested status");
        }

        product.setStatus(newStatus);
        product.setUpdatedBy(request.getChangedBy());

        Product updatedProduct = productRepository.save(product);

        ProductStatusHistory history = new ProductStatusHistory();
        history.setProduct(product);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(request.getChangedBy());
        history.setReason(request.getReason());
        history.setChangedAt(LocalDateTime.now());

        productStatusHistoryRepository.save(history);

        return success(2328, "Product status updated successfully", mapToResponse(updatedProduct));
    }

    @Override
    public ApiResponse<Void> deleteProduct(String productUuid) {

        Product product = getProductEntity(productUuid);

        if (product.getStatus() == ProductStatus.DELETED) {
            throw new BusinessException("Product is already deleted");
        }

        ProductStatus previousStatus = product.getStatus();

        product.setStatus(ProductStatus.DELETED);
        productRepository.save(product);

        ProductStatusHistory history = new ProductStatusHistory();
        history.setProduct(product);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(ProductStatus.DELETED);
        history.setChangedBy("SYSTEM");
        history.setReason("Product deleted");
        history.setChangedAt(LocalDateTime.now());

        productStatusHistoryRepository.save(history);

        return success(2329, "Product deleted successfully", null);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ApiResponse<Page<ProductStatusHistoryResponseDto>> getProductStatusHistory(
            String productUuid,
            Pageable pageable) {

        Product product = getProductEntity(productUuid);

        Page<ProductStatusHistoryResponseDto> history = productStatusHistoryRepository
                .findByProductIdOrderByChangedAtDesc(product.getId(), pageable)
                .map(this::mapHistoryToResponse);

        return success(2390, "Product status history fetched successfully", history);
    }

    private Product getProductEntity(String productUuid) {

        return productRepository.findByProductUuid(productUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with UUID: " + productUuid));
    }

    private ProductResponseDto mapToResponse(Product product) {

        return ProductResponseDto.builder()
                .id(product.getId())
                .productUuid(product.getProductUuid())
                .productCode(product.getProductCode())
                .name(product.getName())
                .slug(product.getSlug())
                .shortDescription(product.getShortDescription())
                .description(product.getDescription())
                .categoryUuid(product.getCategory().getCategoryUuid())
                .categoryName(product.getCategory().getName())
                .brandUuid(product.getBrand() != null
                        ? product.getBrand().getBrandUuid() : null)
                .brandName(product.getBrand() != null
                        ? product.getBrand().getName() : null)
                .status(product.getStatus())
                .featured(product.getFeatured())
                .taxPercentage(product.getTaxPercentage())
                .createdBy(product.getCreatedBy())
                .updatedBy(product.getUpdatedBy())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private ProductStatusHistoryResponseDto mapHistoryToResponse(
            ProductStatusHistory history) {

        return ProductStatusHistoryResponseDto.builder()
                .id(history.getId())
                .productUuid(history.getProduct().getProductUuid())
                .previousStatus(history.getPreviousStatus())
                .newStatus(history.getNewStatus())
                .changedBy(history.getChangedBy())
                .reason(history.getReason())
                .changedAt(history.getChangedAt())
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