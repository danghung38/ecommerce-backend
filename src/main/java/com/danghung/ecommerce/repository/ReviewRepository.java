package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Review;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, String> {
    Optional<Review> findByOrderItem_Id(String orderItemId);

    Optional<Review> findByIdAndDeletedFalse(String id);

    @EntityGraph(attributePaths = {"user", "orderItem.productVariant"})
    @Query("select r from Review r where r.deleted = false and r.orderItem.productVariant.product.id = :productId order by r.createdAt desc, r.id desc")
    List<Review> findByProductId(@Param("productId") String productId);
}
