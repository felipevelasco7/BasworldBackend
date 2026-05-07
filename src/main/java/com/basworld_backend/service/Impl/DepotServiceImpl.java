package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.DepotDTO;
import com.basworld_backend.entity.Country;
import com.basworld_backend.entity.Depot;
import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.mapper.DepotMapper;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.service.DepotService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class DepotServiceImpl implements DepotService {
    private final DepotRepository depotRepository;
    private final DepotMapper depotMapper;
    private final ProductDepotRepository productDepotRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public DepotServiceImpl(DepotRepository repo, DepotMapper mapper, ProductDepotRepository productDepotRepository) {
        this.depotRepository = repo;
        this.depotMapper = mapper;
        this.productDepotRepository = productDepotRepository;
    }

    @Override
    public DepotDTO createDepot(DepotDTO depotDTO) {
        Depot depot = depotMapper.convertToDepot(depotDTO);
        depot.setCountry(resolveCountry(depotDTO.getCountryId()));
        return depotMapper.toDepotDTO(depotRepository.save(depot));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepotDTO> getAllDepots() {
        return depotRepository.findAll().stream().map(depotMapper::toDepotDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepotDTO getDepotById(Long id) {
        Depot depot = depotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Depot not found"));
        return depotMapper.toDepotDTO(depot);
    }

    @Override
    public DepotDTO updateDepot(Long id, DepotDTO depotDTO) {
        Depot existing = depotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Depot not found"));
        existing.setName(depotDTO.getName());
        existing.setLocation(depotDTO.getLocation());
        existing.setDescription(depotDTO.getDescription());
        existing.setActive(depotDTO.isActive());
        if (depotDTO.getCountryId() != null) {
            existing.setCountry(resolveCountry(depotDTO.getCountryId()));
        }
        Depot saved = depotRepository.save(existing);
        return depotMapper.toDepotDTO(saved);
    }

    @Override
    public void deleteDepot(Long id) {
        Depot depot = depotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Depot not found"));
        
        // Check if any products in this depot have stock
        List<ProductDepot> productDepots = productDepotRepository.findById_DepotId(id);
        for (ProductDepot pd : productDepots) {
            if (pd.getStockQuantity() != null && pd.getStockQuantity() > 0) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete depot: products are still in stock"
                );
            }
        }
        
        depotRepository.delete(depot);
    }

    private Country resolveCountry(Long countryId) {
        Country country = entityManager.find(Country.class, countryId);
        if (country == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Country not found");
        }
        return country;
    }
} 
