package com.shopsphere.product.dto.response;

import com.shopsphere.product.enums.AttributeDataType;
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
public class ProductAttributeResponseDto {

    private Long id;
    private String attributeUuid;
    private String name;
    private String attributeCode;
    private AttributeDataType dataType;
    private Boolean filterable;
    private Boolean required;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}