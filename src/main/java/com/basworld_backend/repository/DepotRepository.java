package com.basworld_backend.repository;

import com.basworld_backend.entity.Depot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepotRepository extends JpaRepository<Depot, Long> {
    List<Depot> findByCountryId(Long countryId);
    long countByCountryId(Long countryId);
}
