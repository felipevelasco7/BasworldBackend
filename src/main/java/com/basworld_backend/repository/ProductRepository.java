package com.basworld_backend.repository;

import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByStatus(ProductStatus status);
    List<Product> findByCategoryId(Long categoryId);

    List<Product> findBySubcategoryId(Long subcategoryId);
    List<Product> findByProductType(ProductTypeName productTypeName);

    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByProductTypeAndStatus(ProductTypeName productTypeName, ProductStatus status);
    List<Product> findAll(Specification<Product> spec);
}
