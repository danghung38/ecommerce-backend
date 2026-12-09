package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.ProductVariant;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {
    boolean existsBySku(String sku);

    @EntityGraph(attributePaths = "product")
    Optional<ProductVariant> findByIdAndDeletedFalse(String id);
}
