package com.shopsphere.product.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantRequestDto {

    @NotBlank(message = "SKU is required")
    @Size(max = 100, message = "SKU cannot exceed 100 characters")
    private String sku;

    @NotBlank(message = "Variant name is required")
    @Size(max = 150, message = "Variant name cannot exceed 150 characters")
    private String variantName;

    @Size(max = 80, message = "Color cannot exceed 80 characters")
    private String color;

    @Size(max = 50, message = "Size cannot exceed 50 characters")
    private String size;

    @Size(max = 100, message = "Barcode cannot exceed 100 characters")
    private String barcode;

    @DecimalMin(value = "0.001", message = "Weight must be greater than zero")
    private BigDecimal weight;

    @Size(max = 20, message = "Weight unit cannot exceed 20 characters")
    private String weightUnit;

    private Boolean active;
}