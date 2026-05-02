package com.basworld_backend.repository;

import com.basworld_backend.entity.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long> {
    List<ProductPrice> findByProductId(Long productId);
    List<ProductPrice> findByProductIdAndDepotId(Long productId, Long depotId);
}
