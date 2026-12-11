package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.ProductVariant;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {
    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from ProductVariant v where v.id = :id and v.deleted = false")
    Optional<ProductVariant> findByIdForUpdate(@Param("id") String id);

    @EntityGraph(attributePaths = "product")
    @Query("""
            select v from ProductVariant v
            where v.product.id = :productId and v.deleted = false
              and (:activeOnly = false or v.isActive = true)
            order by v.createdAt, v.id
            """)
    List<ProductVariant> findByProductId(@Param("productId") String productId,
                                       @Param("activeOnly") boolean activeOnly);

    @EntityGraph(attributePaths = "product")
    Optional<ProductVariant> findByIdAndDeletedFalse(String id);
}
