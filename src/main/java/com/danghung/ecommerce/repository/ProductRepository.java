package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, String> {
    boolean existsByCategory_IdAndDeletedFalse(String categoryId);

    Optional<Product> findByIdAndDeletedFalse(String id);

    @Query("""
            select new com.danghung.ecommerce.dto.response.ProductSummaryResponse(
                p.id, p.category.id, p.category.name, p.name, p.description, p.thumbnailUrl, p.isActive,
                (select min(v.price) from ProductVariant v
                 where v.product = p and v.deleted = false and v.isActive = true
                   and (:minPrice is null or v.price >= :minPrice)
                   and (:maxPrice is null or v.price <= :maxPrice)), p.version)
            from Product p
            where p.deleted = false
              and (:activeOnly = false or p.isActive = true)
              and (:filterCategories = false or p.category.id in :categoryIds)
              and (:keyword is null or lower(p.name) like lower(concat('%', :keyword, '%')))
              and ((:minPrice is null and :maxPrice is null) or exists (
                  select 1 from ProductVariant v
                  where v.product = p and v.deleted = false and v.isActive = true
                    and (:minPrice is null or v.price >= :minPrice)
                    and (:maxPrice is null or v.price <= :maxPrice)))
            """)
    Page<ProductSummaryResponse> findCatalog(@Param("activeOnly") boolean activeOnly,
                                            @Param("filterCategories") boolean filterCategories,
                                            @Param("categoryIds") List<String> categoryIds,
                                            @Param("keyword") String keyword,
                                            @Param("minPrice") BigDecimal minPrice,
                                            @Param("maxPrice") BigDecimal maxPrice,
                                            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id and p.deleted = false")
    Optional<Product> findByIdForUpdate(@Param("id") String id);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findByIdAndDeletedFalseAndIsActiveTrue(String id);
}
