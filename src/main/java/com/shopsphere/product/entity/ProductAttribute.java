package com.shopsphere.product.entity;

import com.shopsphere.product.enums.AttributeDataType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "product_attributes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_attribute_code", columnNames = "attribute_code")
        },
        indexes = {
                @Index(name = "idx_attribute_name", columnList = "name")
        }
)
public class ProductAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attribute_uuid", nullable = false, unique = true, updatable = false, length = 36)
    private String attributeUuid;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "attribute_code", nullable = false, length = 100)
    private String attributeCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false, length = 30)
    private AttributeDataType dataType;

    @Column(name = "is_filterable", nullable = false)
    @Builder.Default
    private Boolean filterable = false;

    @Column(name = "is_required", nullable = false)
    @Builder.Default
    private Boolean required = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    @OneToMany(mappedBy = "attribute", fetch = FetchType.LAZY)
    @Builder.Default
    private List<ProductAttributeValue> attributeValues = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {

        if (attributeUuid == null) {
            attributeUuid = UUID.randomUUID().toString();
        }

        if (filterable == null) {
            filterable = false;
        }
        if (required == null) {
            required = false;
        }
        if (active == null) {
            active = true;
        }
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}