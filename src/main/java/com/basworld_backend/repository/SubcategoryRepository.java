package com.basworld_backend.repository;

import com.basworld_backend.entity.Subcategory;
import com.basworld_backend.entity.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {
    List<Subcategory> findByCategoryIdAndActiveTrue(Long categoryId);

    Optional<Subcategory> findByNameAndCategoryId(String name, Long categoryId);

    List<Subcategory> findByCategoryId(Long categoryId);

    List<Subcategory> findByCategoryIdAndStatus(Long categoryId, Status status);
    //new methods

}