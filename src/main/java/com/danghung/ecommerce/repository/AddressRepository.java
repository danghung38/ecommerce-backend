package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, String> {
    Optional<Address> findByIdAndUser_IdAndDeletedFalse(String id, String userId);

    Optional<Address> findByUser_IdAndIsDefaultTrueAndDeletedFalse(String userId);

    List<Address> findByUser_IdAndDeletedFalseOrderByIsDefaultDescCreatedAtDesc(String userId);

}
