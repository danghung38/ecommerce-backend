package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.TrackingLog;
import java.util.List;

import com.danghung.ecommerce.enums.OrderStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface TrackingLogRepository extends JpaRepository<TrackingLog, String> {
    @Query("""
    select t from TrackingLog t
    join t.order o
    where o.trackingNumber = :trackingNumber
    order by t.createdAt asc, t.id asc
    """)
    List<TrackingLog> findByTrackingNumber(@Param("trackingNumber") String trackingNumber);

    @EntityGraph(attributePaths = {"order", "order.user"})
    @Query("""
    select t from TrackingLog t
    where t.isNotified = false
      and t.status in :statuses
    order by t.createdAt asc
    """)
    List<TrackingLog> findPendingNotifications(@Param("statuses") List<OrderStatus> statuses, Pageable pageable);

    @Modifying
    @Transactional
    @Query("update TrackingLog t set t.isNotified = true where t.id = :id")
    void markAsNotified(@Param("id") String id);
}
