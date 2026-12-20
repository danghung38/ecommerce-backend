package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, String> {
    @Query("""
            select u from User u
            where u.deleted = false and u.isActive = true and u.isBlocked = false
              and (:shipperId is null or u.id = :shipperId)
              and exists (select ur from UserRole ur where ur.user = u
                  and ur.deleted = false and ur.role.deleted = false
                  and ur.role.name = com.danghung.ecommerce.enums.RoleName.SHIPPER)
            order by u.fullName, u.id
            """)
    List<User> findAvailableShippers(@Param("shipperId") String shipperId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") String id);

    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByPhone(String phone);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhone(String phone);
}
