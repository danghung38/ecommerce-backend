package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.ProductVariant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {
    boolean existsBySku(String sku);
    Optional<ProductVariant> findByIdAndDeletedFalse(String id);
}
