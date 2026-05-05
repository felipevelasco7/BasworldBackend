package com.basworld_backend.repository;

import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByProductTypeAndActiveTrue(ProductType productType);

    Optional<Category> findByNameAndProductType(String name, ProductType productType);

    List<Category> findByProductType(ProductType productType);

    List<Category> findByActive(Boolean isActive);

    //new methods
    //List<Category> findByProductTypeId(Long productTypeId);
    List<Category> findByActiveTrue();
}