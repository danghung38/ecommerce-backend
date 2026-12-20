package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    @Query("""
            select i from OrderItem i join fetch i.order o
            where i.id = :id and i.deleted = false and o.deleted = false
              and o.user.id = :userId and o.orderStatus = OrderStatus.DELIVERED
            """)
    Optional<OrderItem> findForReview(@Param("id") String id, @Param("userId") String userId);

    @EntityGraph(attributePaths = "productVariant.product")
    @Query("select i from OrderItem i where i.order.id in :orderIds order by i.createdAt, i.id")
    List<OrderItem> findByOrderIds(@Param("orderIds") Collection<String> orderIds);
}
