package com.shopsphere.product.dto.request;

import com.shopsphere.product.enums.AttributeDataType;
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
public class ProductAttributeRequestDto {

    @NotBlank(message = "Attribute name is required")
    @Size(max = 150, message = "Attribute name cannot exceed 150 characters")
    private String name;

    @NotBlank(message = "Attribute code is required")
    @Size(max = 100, message = "Attribute code cannot exceed 100 characters")
    private String attributeCode;

    @NotNull(message = "Attribute data type is required")
    private AttributeDataType dataType;

    private Boolean filterable;

    private Boolean required;

    private Boolean active;
}