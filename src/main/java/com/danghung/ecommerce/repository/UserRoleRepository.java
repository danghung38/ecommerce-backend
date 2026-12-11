package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.UserRole;
import com.danghung.ecommerce.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface UserRoleRepository extends JpaRepository<UserRole, String> {
    @Query("""
            select ur.role.name from UserRole ur
            where ur.user.id = :userId
              and ur.deleted = false
              and ur.role.deleted = false
            """)
    Set<RoleName> findActiveRoleNames(@Param("userId") String userId);
}
