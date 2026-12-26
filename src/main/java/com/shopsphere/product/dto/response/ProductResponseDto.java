package com.shopsphere.product.dto.response;

import com.shopsphere.product.enums.ProductStatus;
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
public class ProductResponseDto {

    private Long id;
    private String productUuid;
    private String productCode;
    private String name;
    private String slug;
    private String shortDescription;
    private String description;

    private String categoryUuid;
    private String categoryName;

    private String brandUuid;
    private String brandName;

    private ProductStatus status;
    private Boolean featured;
    private BigDecimal taxPercentage;

    private String createdBy;
    private String updatedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}