package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Product;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
    Optional<Product> findByIdAndDeletedFalse(String id);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByDeletedFalseAndIsActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findByIdAndDeletedFalseAndIsActiveTrue(String id);
}