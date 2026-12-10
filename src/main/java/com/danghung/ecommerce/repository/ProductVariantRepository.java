package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.ProductVariant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {
    boolean existsBySku(String sku);

    @EntityGraph(attributePaths = "product")
    Optional<ProductVariant> findByIdAndDeletedFalse(String id);

    @EntityGraph(attributePaths = "product")
    Optional<ProductVariant> findByIdAndProduct_IdAndDeletedFalse(String id, String productId);

    @EntityGraph(attributePaths = "product")
    @Query("select v from ProductVariant v where v.product.id in :productIds "
            + "and v.deleted = false and v.isActive = true order by v.price, v.createdAt")
    List<ProductVariant> findActiveByProductIds(@Param("productIds") Collection<String> productIds);

    @EntityGraph(attributePaths = "product")
    @Query("select v from ProductVariant v where v.product.id = :productId "
            + "and v.deleted = false and v.isActive = true order by v.createdAt")
    List<ProductVariant> findActiveByProductId(@Param("productId") String productId);
}
