package com.shopsphere.product.dto.request;

import com.shopsphere.product.enums.ProductStatus;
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
public class ProductStatusUpdateRequestDto {

    @NotNull(message = "Product status is required")
    private ProductStatus status;

    @NotBlank(message = "Changed by is required")
    @Size(max = 100, message = "Changed by cannot exceed 100 characters")
    private String changedBy;

    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;
}