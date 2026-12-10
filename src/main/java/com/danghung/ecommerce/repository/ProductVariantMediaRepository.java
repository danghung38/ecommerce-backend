package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.ProductVariantMedia;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductVariantMediaRepository extends JpaRepository<ProductVariantMedia, String> {
    @EntityGraph(attributePaths = "productVariant")
    @Query("select m from ProductVariantMedia m where m.productVariant.id in :variantIds "
            + "and m.deleted = false order by m.sortOrder, m.createdAt")
    List<ProductVariantMedia> findByVariantIds(@Param("variantIds") Collection<String> variantIds);
}
