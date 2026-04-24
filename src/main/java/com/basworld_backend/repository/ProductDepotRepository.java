package com.basworld_backend.repository;

import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.entity.ProductDepotId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductDepotRepository extends JpaRepository<ProductDepot, ProductDepotId> {
    List<ProductDepot> findById_DepotId(Long depotId);
    List<ProductDepot> findById_ProductId(Long productId);
}
