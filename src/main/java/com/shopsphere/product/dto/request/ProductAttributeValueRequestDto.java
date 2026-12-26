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
public class ProductAttributeValueRequestDto {

    @NotBlank(message = "Attribute UUID is required")
    private String attributeUuid;

    @NotBlank(message = "Attribute value is required")
    @Size(max = 500, message = "Attribute value cannot exceed 500 characters")
    private String attributeValue;
}