package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, String> {
    Optional<Inventory> findByProductVariant_Id(String productVariantId);

    @EntityGraph(attributePaths = "productVariant")
    List<Inventory> findByProductVariant_IdIn(Collection<String> variantIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventory i where i.productVariant.id = :productVariantId")
    Optional<Inventory> findByProductVariantIdForUpdate(@Param("productVariantId") String productVariantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventory i where i.productVariant.id in :variantIds order by i.id")
    List<Inventory> findAllForUpdate(@Param("variantIds") Collection<String> variantIds);
}
