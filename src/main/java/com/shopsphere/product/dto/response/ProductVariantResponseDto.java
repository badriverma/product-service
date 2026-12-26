package com.shopsphere.product.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantResponseDto {

    private Long id;
    private String variantUuid;

    private String productUuid;
    private String productName;

    private String sku;
    private String variantName;
    private String color;
    private String size;
    private String barcode;

    private BigDecimal weight;
    private String weightUnit;

    private Boolean active;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}