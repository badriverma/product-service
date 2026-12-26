package com.shopsphere.product.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
public class ProductReviewRequestDto {

    @NotBlank(message = "Customer UUID is required")
    @Pattern(regexp = "^[0-9a-fA-F-]{36}$", message = "Customer UUID must be a valid UUID")
    private String customerUuid;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating cannot exceed 5")
    private Integer rating;

    @Size(max = 200, message = "Review title cannot exceed 200 characters")
    private String title;

    @Size(max = 5000, message = "Review comment cannot exceed 5000 characters")
    private String comment;
}