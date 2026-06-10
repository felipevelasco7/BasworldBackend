package com.basworld_backend.repository;

import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.entity.ProductDepotId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductDepotRepository extends JpaRepository<ProductDepot, ProductDepotId> {
    List<ProductDepot> findById_DepotId(Long depotId);
    List<ProductDepot> findById_ProductId(Long productId);
    Optional<ProductDepot> findById_ProductIdAndId_DepotId(Long productId, Long depotId);
    long countById_DepotId(Long depotId);
    long countById_ProductId(Long productId);
}

