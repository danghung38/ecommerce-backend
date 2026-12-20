package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    @EntityGraph(attributePaths = "productVariant.product")
    @Query("select i from OrderItem i where i.order.id in :orderIds order by i.createdAt, i.id")
    List<OrderItem> findByOrderIds(@Param("orderIds") Collection<String> orderIds);
}
