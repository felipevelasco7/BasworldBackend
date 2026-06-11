package com.basworld_backend.repository;

import com.basworld_backend.entity.ProductRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRuleRepository extends JpaRepository<ProductRule, Long> {

    Optional<ProductRule> findByProductDepotIdProductIdAndProductDepotIdDepotId(Long productId, Long depotId);

    List<ProductRule> findAllByOrderByCreatedAtDesc();
    List<ProductRule> findByProductDepotIdProductIdOrderByCreatedAtDesc(Long productId);
    List<ProductRule> findByProductDepotIdDepotIdOrderByCreatedAtDesc(Long depotId);
    long countByProductDepotIdProductIdAndProductDepotIdDepotId(Long productId, Long depotId);

}
