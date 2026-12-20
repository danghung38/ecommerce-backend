package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, String> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
            select i from CartItem i
            join fetch i.productVariant v join fetch v.product
            where i.cart.id = :cartId and i.id in :ids and i.deleted = false
            order by v.id, i.id
            """)
    List<CartItem> findSelectedForCheckout(@Param("cartId") String cartId,
                                         @Param("ids") Collection<String> ids);

    @EntityGraph(attributePaths = {"productVariant.product"})
    List<CartItem> findByCart_IdAndDeletedFalseOrderByCreatedAtDesc(String cartId);

    List<CartItem> findByCart_IdAndDeletedFalse(String cartId);

    @EntityGraph(attributePaths = {"productVariant.product"})
    List<CartItem> findByCart_IdAndIdInAndDeletedFalseOrderById(String cartId, Collection<String> ids);

    @EntityGraph(attributePaths = {"productVariant.product"})
    Optional<CartItem> findByIdAndCart_IdAndDeletedFalse(String id, String cartId);

    @EntityGraph(attributePaths = {"productVariant.product"})
    Optional<CartItem> findByCart_IdAndProductVariant_Id(String cartId, String productVariantId);
}
