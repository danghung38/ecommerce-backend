package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.Category;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, String> {
    boolean existsByNameIgnoreCaseAndIdNot(String name, String id);
    boolean existsByParent_IdAndDeletedFalse(String parentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Category> findByNameIgnoreCase(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Category c where c.id = :id and c.deleted = false")
    Optional<Category> findByIdForUpdate(@Param("id") String id);

    @Query("""
            select c from Category c
            where c.deleted = false and (:activeOnly = false or c.isActive = true)
            order by c.name
            """)
    List<Category> findAllNotDeleted(@Param("activeOnly") boolean activeOnly);
}
