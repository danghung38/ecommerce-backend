package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.OrderReturn;
import com.danghung.ecommerce.enums.ReturnOriginType;
import com.danghung.ecommerce.enums.ReturnStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderReturnRepository extends JpaRepository<OrderReturn, String> {
    boolean existsByOrder_Id(String orderId);

    @EntityGraph(attributePaths = "order")
    @Query("""
                select r from OrderReturn r
                where (:status is null or r.status = :status)
                  and (:from is null or r.createdAt >= :from)
                  and (:to is null or r.createdAt < :to)
                  and (
                      :lastCreatedAt is null
                      or r.createdAt < :lastCreatedAt
                      or (r.createdAt = :lastCreatedAt and r.id < :lastId)
                  )
                order by r.createdAt desc, r.id desc
            """)
    List<OrderReturn> findBatchForExport(@Param("status") ReturnStatus status,
                                         @Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to,
                                         @Param("lastCreatedAt") LocalDateTime lastCreatedAt,
                                         @Param("lastId") String lastId,
                                         Pageable pageable);


    @EntityGraph(attributePaths = "order")
    @Query("""
            select r from OrderReturn r
            where (:status is null or r.status = :status)
              and (:type is null or r.originType =: type)
              and (:from is null or r.createdAt >= :from)
              and (:to is null or r.createdAt < :to)
    """)
    Page<OrderReturn> findAllOrderReturn(@Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to,
                                         @Param("status") ReturnStatus status,
                                         @Param("type")  ReturnOriginType type,
                                         Pageable pageable);

    long countByStatusIn(List<ReturnStatus> statuses);

    @Query("""
        select coalesce(sum(r.refundAmount), 0)
        from OrderReturn r
        where r.status = ReturnStatus.REFUNDED
          and (:from is null or r.updatedAt >= :from)
          and (:to is null or r.updatedAt < :to)
        """)
    BigDecimal sumRefundedAmount(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
