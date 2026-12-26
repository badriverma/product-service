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
public class ProductPriceResponseDto {

    private Long id;

    private String productUuid;
    private String variantUuid;

    private BigDecimal mrp;
    private BigDecimal sellingPrice;
    private BigDecimal discountPercentage;

    private String currencyCode;

    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;

    private Boolean active;
    private LocalDateTime createdAt;
}