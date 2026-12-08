package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, String> {
    @EntityGraph(attributePaths = "role")
    List<UserRole> findByUser_Id(String userId);
}
