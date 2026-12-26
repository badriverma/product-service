package com.shopsphere.product.repository;

import com.shopsphere.product.entity.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {

    Optional<ProductAttribute> findByAttributeUuid(String attributeUuid);

    boolean existsByAttributeUuid(String attributeUuid);

    boolean existsByAttributeCode(String attributeCode);

    boolean existsByAttributeCodeAndIdNot(String attributeCode, Long id);

    List<ProductAttribute> findByActiveTrue();

    List<ProductAttribute> findByFilterableTrueAndActiveTrue();
}