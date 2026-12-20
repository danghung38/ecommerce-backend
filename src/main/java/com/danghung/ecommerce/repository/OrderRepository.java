package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Order;
import com.danghung.ecommerce.enums.OrderStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, String> {
    long countByDeletedFalse();

    long countByDeletedFalseAndOrderStatusIn(List<OrderStatus> statuses);

    @Query("""
            select coalesce(sum(o.grandTotal), 0) from Order o
            where o.deleted = false and o.orderStatus = com.danghung.ecommerce.enums.OrderStatus.DELIVERED
              and o.paymentStatus = com.danghung.ecommerce.enums.PaymentStatus.PAID
              and (:from is null or o.createdAt >= :from)
              and (:to is null or o.createdAt < :to)
            """)
    BigDecimal sumDeliveredRevenue(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @EntityGraph(attributePaths = {"carrier", "voucher", "shipper"})
    @Query("""
            select o from Order o
            where o.deleted = false
              and (:status is null or o.orderStatus = :status)
            """)
    Page<Order> findOrders(@Param("status") OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"carrier", "voucher", "shipper"})
    @Query("""
            select o from Order o
            where o.shipper.id = :shipperId and o.deleted = false
              and (:status is null or o.orderStatus = :status)
            """)
    Page<Order> findAssignedOrders(@Param("shipperId") String shipperId,
                                   @Param("status") OrderStatus status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id and o.shipper.id = :shipperId")
    Optional<Order> findByIdAndShipperIdForUpdate(@Param("id") String id, @Param("shipperId") String shipperId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id and o.user.id = :userId")
    Optional<Order> findByIdAndUser_IdForUpdate(@Param("id") String id, @Param("userId") String userId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id and o.deleted = false")
    Optional<Order> findByIdForUpdate(@Param("id") String id);

    @EntityGraph(attributePaths = {"carrier", "voucher", "shipper"})
    @Query("""
            select o from Order o
            where o.user.id = :userId
              and (:status is null or o.orderStatus = :status)
            """)
    Page<Order> findMyOrders(@Param("userId") String userId, @Param("status") OrderStatus status, Pageable pageable);

    @Query("""
            select o.id from Order o
            where o.deleted = false and o.paymentMethod = 'PAYOS'
              and o.paymentStatus = 'AWAITING_PAYMENT' and o.orderStatus = 'PENDING'
              and o.createdAt <= :cutoff
            order by o.createdAt, o.id
            """)
    List<String> findExpiredPaymentIds(@Param("cutoff") LocalDateTime cutoff, Pageable pageable);
}
