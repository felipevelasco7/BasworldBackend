package com.basworld_backend.repository;

import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameAndProductType(String name, ProductType productType);
}
