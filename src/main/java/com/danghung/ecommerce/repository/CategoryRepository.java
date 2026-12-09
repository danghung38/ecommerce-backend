package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Category;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> {
    Optional<Category> findByIdAndDeletedFalse(String id);
    boolean existsByNameAndDeletedFalse(String name);
}
