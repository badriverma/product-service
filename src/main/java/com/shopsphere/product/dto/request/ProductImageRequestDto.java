package com.shopsphere.product.dto.request;

import jakarta.validation.constraints.NotBlank;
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
public class ProductImageRequestDto {

    private String variantUuid;

    @NotBlank(message = "Image URL is required")
    @Size(max = 1000, message = "Image URL cannot exceed 1000 characters")
    private String imageUrl;

    @Size(max = 255, message = "Alt text cannot exceed 255 characters")
    private String altText;

    private Integer displayOrder;

    private Boolean primaryImage;
}