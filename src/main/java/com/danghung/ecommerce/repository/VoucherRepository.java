package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Voucher;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface VoucherRepository extends JpaRepository<Voucher, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Voucher v where v.id = :id")
    Optional<Voucher> findForUsageUpdate(@Param("id") String id);

    Optional<Voucher> findByIdAndDeletedFalse(String id);

    List<Voucher> findByDeletedFalseOrderByCreatedAtDesc();

    @Query("""
            select v from Voucher v
            where v.deleted = false
              and v.isActive = true
              and v.startAt <= :now
              and v.endAt > :now
              and (v.usageLimit is null or v.usedCount < v.usageLimit)
            order by v.startAt desc
            """)
    List<Voucher> findAvailable(@Param("now") LocalDateTime now);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Voucher v where v.id = :id and v.deleted = false")
    Optional<Voucher> findByIdForUpdate(@Param("id") String id);
}
