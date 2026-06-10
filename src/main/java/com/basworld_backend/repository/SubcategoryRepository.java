package com.basworld_backend.repository;

import com.basworld_backend.entity.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {
    Optional<Subcategory> findByNameAndCategoryId(String name, Long categoryId);
    long countByCategoryId(Long categoryId);
}
