package com.shopsphere.product.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttributeValueResponseDto {

    private Long id;

    private String productUuid;
    private String variantUuid;

    private String attributeUuid;
    private String attributeName;
    private String attributeCode;

    private String attributeValue;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}