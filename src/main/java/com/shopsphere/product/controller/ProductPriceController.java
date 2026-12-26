package com.shopsphere.product.controller;
import com.shopsphere.product.dto.request.ProductPriceRequestDto;import com.shopsphere.product.dto.response.ProductPriceResponseDto;import com.shopsphere.product.service.ProductPriceService;import com.shopsphere.product.util.ApiResponse;import jakarta.validation.Valid;import lombok.RequiredArgsConstructor;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1") @RequiredArgsConstructor
public class ProductPriceController { private final ProductPriceService service;
 @PostMapping("/products/{productUuid}/prices") public ApiResponse<ProductPriceResponseDto> addProduct(@PathVariable String productUuid,@Valid @RequestBody ProductPriceRequestDto r){return service.addProductPrice(productUuid,r);}
 @PostMapping("/variants/{variantUuid}/prices") public ApiResponse<ProductPriceResponseDto> addVariant(@PathVariable String variantUuid,@Valid @RequestBody ProductPriceRequestDto r){return service.addVariantPrice(variantUuid,r);}
 @GetMapping("/prices/{priceId}") public ApiResponse<ProductPriceResponseDto> get(@PathVariable Long priceId){return service.getPrice(priceId);}
 @PutMapping("/prices/{priceId}") public ApiResponse<ProductPriceResponseDto> update(@PathVariable Long priceId,@Valid @RequestBody ProductPriceRequestDto r){return service.updatePrice(priceId,r);}
 @GetMapping("/products/{productUuid}/prices") public ApiResponse<List<ProductPriceResponseDto>> productPrices(@PathVariable String productUuid){return service.getProductPrices(productUuid);}
 @GetMapping("/variants/{variantUuid}/prices") public ApiResponse<List<ProductPriceResponseDto>> variantPrices(@PathVariable String variantUuid){return service.getVariantPrices(variantUuid);}
 @GetMapping("/products/{productUuid}/current-price") public ApiResponse<ProductPriceResponseDto> currentProduct(@PathVariable String productUuid){return service.getCurrentProductPrice(productUuid);}
 @GetMapping("/variants/{variantUuid}/current-price") public ApiResponse<ProductPriceResponseDto> currentVariant(@PathVariable String variantUuid){return service.getCurrentVariantPrice(variantUuid);}
}
