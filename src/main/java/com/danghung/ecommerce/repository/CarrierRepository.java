package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Carrier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CarrierRepository extends JpaRepository<Carrier, String> {
    Optional<Carrier> findByIdAndDeletedFalseAndIsActiveTrue(String id);
    List<Carrier> findByDeletedFalseAndIsActiveTrueOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
}
