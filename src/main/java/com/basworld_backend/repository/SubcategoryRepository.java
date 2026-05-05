package com.basworld_backend.repository;

import com.basworld_backend.entity.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {
    List<Subcategory> findByCategoryIdAndIsActiveTrue(Long categoryId);

    List<Subcategory> findByIsActive(Boolean isActive);

    Optional<Subcategory> findByNameAndCategoryId(String name, Long categoryId);

    List<Subcategory> findByCategoryId(Long categoryId);

    //new methods
    List<Subcategory> findByCategoryId(Long categoryId);
    List<Subcategory> findByActiveTrue();

}