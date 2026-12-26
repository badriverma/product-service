
package com.shopsphere.product.service.impl;

import com.shopsphere.product.dto.request.ProductPriceRequestDto;
import com.shopsphere.product.dto.response.ProductPriceResponseDto;
import com.shopsphere.product.entity.Product;
import com.shopsphere.product.entity.ProductPrice;
import com.shopsphere.product.entity.ProductVariant;
import com.shopsphere.product.enums.ProductStatus;
import com.shopsphere.product.exception.BusinessException;
import com.shopsphere.product.exception.ResourceNotFoundException;
import com.shopsphere.product.repository.ProductPriceRepository;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.repository.ProductVariantRepository;
import com.shopsphere.product.service.ProductPriceService;
import com.shopsphere.product.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductPriceServiceImpl implements ProductPriceService {

 private final ProductPriceRepository priceRepository;
 private final ProductRepository productRepository;
 private final ProductVariantRepository variantRepository;

 @Override
 public ApiResponse<ProductPriceResponseDto> addProductPrice(
         String uuid,
         ProductPriceRequestDto request
 ) {
  try {
   Product product = getProduct(uuid);

   validatePriceRequest(request);

   ProductPrice savedPrice = savePrice(product, null, request);

   return success(
           2350,
           "Product price added successfully",
           map(savedPrice)
   );

  } catch (RuntimeException e) {
   throw e;
  }
 }

 @Override
 public ApiResponse<ProductPriceResponseDto> addVariantPrice(
         String uuid,
         ProductPriceRequestDto request
 ) {
  try {
   ProductVariant variant = getVariant(uuid);

   validatePriceRequest(request);

   ProductPrice savedPrice = savePrice(
           variant.getProduct(),
           variant,
           request
   );

   return success(
           2350,
           "Variant price added successfully",
           map(savedPrice)
   );

  } catch (RuntimeException e) {
   throw e;
  }
 }

 @Override
 @Transactional(readOnly = true)
 public ApiResponse<ProductPriceResponseDto> getPrice(Long id) {
  try {
   ProductPrice productPrice = getPriceById(id);

   return success(
           2354,
           "Price fetched successfully",
           map(productPrice)
   );

  } catch (RuntimeException e) {
   throw e;
  }
 }

 @Override
 public ApiResponse<ProductPriceResponseDto> updatePrice(
         Long id,
         ProductPriceRequestDto request
 ) {
  try {
   ProductPrice productPrice = getPriceById(id);

   validatePriceRequest(request);

   if (Boolean.TRUE.equals(productPrice.getActive())
           && productPrice.getEffectiveFrom() != null
           && !productPrice.getEffectiveFrom().isAfter(LocalDateTime.now())) {

    throw new BusinessException(
            "An effective price cannot be edited; create a new price instead"
    );
   }

   LocalDateTime effectiveFrom = request.getEffectiveFrom() == null
           ? LocalDateTime.now()
           : request.getEffectiveFrom();

   validateEffectiveDates(
           effectiveFrom,
           request.getEffectiveTo()
   );

   productPrice.setMrp(request.getMrp());
   productPrice.setSellingPrice(request.getSellingPrice());
   productPrice.setCurrencyCode(request.getCurrencyCode());
   productPrice.setEffectiveFrom(effectiveFrom);
   productPrice.setEffectiveTo(request.getEffectiveTo());

   ProductPrice updatedPrice = priceRepository.save(productPrice);

   return success(
           2351,
           "Price updated successfully",
           map(updatedPrice)
   );

  } catch (RuntimeException e) {
   throw e;
  }
 }

 @Override
 @Transactional(readOnly = true)
 public ApiResponse<List<ProductPriceResponseDto>> getProductPrices(
         String uuid
 ) {
  try {
   Product product = getProduct(uuid);

   List<ProductPriceResponseDto> prices = priceRepository
           .findByProductIdOrderByEffectiveFromDesc(product.getId())
           .stream()
           .filter(price -> price.getVariant() == null)
           .map(this::map)
           .toList();

   return success(
           2352,
           "Product prices fetched successfully",
           prices
   );

  } catch (RuntimeException e) {
   throw e;
  }
 }

 @Override
 @Transactional(readOnly = true)
 public ApiResponse<List<ProductPriceResponseDto>> getVariantPrices(
         String uuid
 ) {
  try {
   ProductVariant variant = getVariant(uuid);

   List<ProductPriceResponseDto> prices = priceRepository
           .findByVariantIdOrderByEffectiveFromDesc(variant.getId())
           .stream()
           .map(this::map)
           .toList();

   return success(
           2352,
           "Variant prices fetched successfully",
           prices
   );

  } catch (RuntimeException e) {
   throw e;
  }
 }

 @Override
 @Transactional(readOnly = true)
 public ApiResponse<ProductPriceResponseDto> getCurrentProductPrice(
         String uuid
 ) {
  try {
   Product product = getProduct(uuid);

   List<ProductPrice> prices = priceRepository
           .findByProductIdOrderByEffectiveFromDesc(product.getId())
           .stream()
           .filter(price -> price.getVariant() == null)
           .toList();

   return getCurrentPrice(prices);

  } catch (RuntimeException e) {
   throw e;
  }
 }

 @Override
 @Transactional(readOnly = true)
 public ApiResponse<ProductPriceResponseDto> getCurrentVariantPrice(
         String uuid
 ) {
  try {
   ProductVariant variant = getVariant(uuid);

   List<ProductPrice> prices = priceRepository
           .findByVariantIdOrderByEffectiveFromDesc(variant.getId());

   return getCurrentPrice(prices);

  } catch (RuntimeException e) {
   throw e;
  }
 }

 private ApiResponse<ProductPriceResponseDto> getCurrentPrice(
         List<ProductPrice> prices
 ) {
  LocalDateTime now = LocalDateTime.now();

  ProductPrice currentPrice = prices.stream()
          .filter(price ->
                  Boolean.TRUE.equals(price.getActive())
                          && price.getEffectiveFrom() != null
                          && !price.getEffectiveFrom().isAfter(now)
                          && (price.getEffectiveTo() == null
                          || price.getEffectiveTo().isAfter(now))
          )
          .findFirst()
          .orElseThrow(() ->
                  new ResourceNotFoundException("Current price not found")
          );

  return success(
          2353,
          "Current price fetched successfully",
          map(currentPrice)
  );
 }

 private ProductPrice savePrice(
         Product product,
         ProductVariant variant,
         ProductPriceRequestDto request
 ) {
  LocalDateTime effectiveFrom = request.getEffectiveFrom() == null
          ? LocalDateTime.now()
          : request.getEffectiveFrom();

  LocalDateTime effectiveTo = request.getEffectiveTo();

  validateEffectiveDates(effectiveFrom, effectiveTo);

  List<ProductPrice> existingPrices;

  if (variant == null) {
   existingPrices = priceRepository
           .findByProductIdOrderByEffectiveFromDesc(product.getId())
           .stream()
           .filter(price -> price.getVariant() == null)
           .toList();
  } else {
   existingPrices = priceRepository
           .findByVariantIdOrderByEffectiveFromDesc(variant.getId());
  }

  for (ProductPrice existingPrice : existingPrices) {

   if (!Boolean.TRUE.equals(existingPrice.getActive())) {
    continue;
   }

   if (existingPrice.getEffectiveFrom() == null) {
    throw new BusinessException(
            "Existing active price has an invalid effective-from date"
    );
   }

   if (existingPrice.getEffectiveFrom().isAfter(effectiveFrom)) {
    throw new BusinessException(
            "A future price already exists for this product scope; adjust it before inserting an earlier price"
    );
   }

   if (existingPrice.getEffectiveFrom().isEqual(effectiveFrom)) {
    throw new BusinessException(
            "A price already exists with the same effective-from date"
    );
   }

   if (existingPrice.getEffectiveTo() == null
           || existingPrice.getEffectiveTo().isAfter(effectiveFrom)) {

    existingPrice.setEffectiveTo(effectiveFrom);

    priceRepository.save(existingPrice);
   }
  }

  ProductPrice productPrice = ProductPrice.builder()
          .product(product)
          .variant(variant)
          .mrp(request.getMrp())
          .sellingPrice(request.getSellingPrice())
          .currencyCode(request.getCurrencyCode())
          .effectiveFrom(effectiveFrom)
          .effectiveTo(effectiveTo)
          .active(true)
          .build();

  return priceRepository.save(productPrice);
 }

 private void validatePriceRequest(ProductPriceRequestDto request) {

  if (request == null) {
   throw new BusinessException("Price request cannot be null");
  }

  if (request.getMrp() == null
          || request.getMrp().compareTo(BigDecimal.ZERO) <= 0) {
   throw new BusinessException("MRP must be greater than zero");
  }

  if (request.getSellingPrice() == null
          || request.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) {
   throw new BusinessException("Selling price cannot be negative");
  }

  if (request.getSellingPrice().compareTo(request.getMrp()) > 0) {
   throw new BusinessException("Selling price cannot be greater than MRP");
  }

  if (request.getCurrencyCode() == null
          || request.getCurrencyCode().isBlank()) {
   throw new BusinessException("Currency code is required");
  }
 }

 private void validateEffectiveDates(
         LocalDateTime effectiveFrom,
         LocalDateTime effectiveTo
 ) {
  if (effectiveFrom == null) {
   throw new BusinessException("Effective-from date is required");
  }

  if (effectiveTo != null && !effectiveTo.isAfter(effectiveFrom)) {
   throw new BusinessException(
           "Effective-to must be after effective-from"
   );
  }
 }

 private Product getProduct(String uuid) {

  Product product = productRepository.findByProductUuid(uuid)
          .orElseThrow(() ->
                  new ResourceNotFoundException("Product not found")
          );

  if (product.getStatus() == ProductStatus.DELETED) {
   throw new ResourceNotFoundException("Product not found");
  }

  return product;
 }

 private ProductVariant getVariant(String uuid) {

  ProductVariant variant = variantRepository.findByVariantUuid(uuid)
          .orElseThrow(() ->
                  new ResourceNotFoundException("Variant not found")
          );

  if (!Boolean.TRUE.equals(variant.getActive())) {
   throw new BusinessException("Variant is inactive");
  }

  return variant;
 }

 private ProductPrice getPriceById(Long id) {

  return priceRepository.findById(id)
          .orElseThrow(() ->
                  new ResourceNotFoundException("Price not found")
          );
 }

 private ProductPriceResponseDto map(ProductPrice productPrice) {

  BigDecimal discountPercentage = productPrice.getMrp()
          .subtract(productPrice.getSellingPrice())
          .multiply(BigDecimal.valueOf(100))
          .divide(productPrice.getMrp(), 2, RoundingMode.HALF_UP);

  return ProductPriceResponseDto.builder()
          .id(productPrice.getId())
          .productUuid(productPrice.getProduct().getProductUuid())
          .variantUuid(
                  productPrice.getVariant() == null
                          ? null
                          : productPrice.getVariant().getVariantUuid()
          )
          .mrp(productPrice.getMrp())
          .sellingPrice(productPrice.getSellingPrice())
          .discountPercentage(discountPercentage)
          .currencyCode(productPrice.getCurrencyCode())
          .effectiveFrom(productPrice.getEffectiveFrom())
          .effectiveTo(productPrice.getEffectiveTo())
          .active(productPrice.getActive())
          .createdAt(productPrice.getCreatedAt())
          .build();
 }

 private <T> ApiResponse<T> success(
         int code,
         String message,
         T data
 ) {
  return ApiResponse.<T>builder()
          .success(true)
          .code(code)
          .message(message)
          .data(data)
          .timestamp(LocalDateTime.now())
          .build();
 }
}
