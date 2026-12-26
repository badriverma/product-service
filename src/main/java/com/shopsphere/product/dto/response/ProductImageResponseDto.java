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
public class ProductImageResponseDto {

    private Long id;

    private String productUuid;
    private String variantUuid;

    private String imageUrl;
    private String altText;

    private Integer displayOrder;
    private Boolean primaryImage;

    private LocalDateTime createdAt;
}