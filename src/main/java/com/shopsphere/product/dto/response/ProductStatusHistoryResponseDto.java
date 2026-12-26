package com.shopsphere.product.dto.response;

import com.shopsphere.product.enums.ProductStatus;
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
public class ProductStatusHistoryResponseDto {

    private Long id;

    private String productUuid;

    private ProductStatus previousStatus;
    private ProductStatus newStatus;

    private String changedBy;
    private String reason;

    private LocalDateTime changedAt;
}