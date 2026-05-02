package com.basworld_backend.repository;

import com.basworld_backend.entity.ProductRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRuleRepository extends JpaRepository<ProductRule, Long> {
    List<ProductRule> findByProductIdAndActiveTrue(Long productId);
}
