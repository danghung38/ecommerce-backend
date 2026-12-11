package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Carrier;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CarrierRepository extends JpaRepository<Carrier, String> {
    Optional<Carrier> findByIdAndDeletedFalseAndIsActiveTrue(String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Carrier> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Carrier c where c.id = :id and c.deleted = false")
    Optional<Carrier> findByIdForUpdate(@Param("id") String id);

    @Query("""
            select c from Carrier c
            where c.deleted = false and (:activeOnly = false or c.isActive = true)
            order by c.name
            """)
    List<Carrier> findAllNotDeleted(@Param("activeOnly") boolean activeOnly);
}
