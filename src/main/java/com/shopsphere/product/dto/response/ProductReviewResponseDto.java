package com.shopsphere.product.dto.response;

import com.shopsphere.product.enums.ReviewStatus;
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
public class ProductReviewResponseDto {

    private Long id;
    private String reviewUuid;

    private String productUuid;
    private String customerUuid;

    private Integer rating;
    private String title;
    private String comment;

    private ReviewStatus status;
    private Boolean verifiedPurchase;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}