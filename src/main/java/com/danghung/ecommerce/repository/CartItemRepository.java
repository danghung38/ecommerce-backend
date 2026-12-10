package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, String> {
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
