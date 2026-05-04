package com.basworld_backend.repository;

import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductTypeName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByProductTypeAndIsActiveTrue(ProductTypeName productTypeName);

    Optional<Category> findByNameAndProductType(String name, ProductTypeName productTypeName);

    List<Category> findByProductType(ProductTypeName productTypeName);

    List<Category> findByIsActive(Boolean isActive);

}