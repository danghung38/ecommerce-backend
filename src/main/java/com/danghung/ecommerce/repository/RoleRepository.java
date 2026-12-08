package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Role;
import com.danghung.ecommerce.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, String> {
    Optional<Role> findByName(RoleName name);
}
