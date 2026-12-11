package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, String> {
    long countByUser_IdAndDeletedFalse(String userId);

    Optional<Address> findByIdAndUser_IdAndDeletedFalse(String id, String userId);

    Optional<Address> findByUser_IdAndIsDefaultTrueAndDeletedFalse(String userId);

    @Query("""
            select a from Address a
            where a.user.id = :userId and a.deleted = false
            order by a.isDefault desc, a.createdAt desc
            """)
    List<Address> findByUserId(@Param("userId") String userId);

}
