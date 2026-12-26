package com.shopsphere.product.dto.request;

import com.shopsphere.product.enums.ReviewStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewStatusUpdateRequestDto {

    @NotNull(message = "Review status is required")
    private ReviewStatus status;

    @NotBlank(message = "Updated by is required")
    @Size(max = 100, message = "Updated by cannot exceed 100 characters")
    private String updatedBy;
}