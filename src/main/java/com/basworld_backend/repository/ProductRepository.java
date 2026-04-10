package com.basworld_backend.repository;

import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByCategory(String category);
}

