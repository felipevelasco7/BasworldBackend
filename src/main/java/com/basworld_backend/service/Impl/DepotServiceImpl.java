package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.DepotDTO;
import com.basworld_backend.entity.Country;
import com.basworld_backend.entity.Depot;
import com.basworld_backend.mapper.DepotMapper;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.service.DepotService;
import com.basworld_backend.service.WebSocketEventPublisher;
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
    private final WebSocketEventPublisher webSocketEventPublisher;

    @PersistenceContext
    private EntityManager entityManager;

    public DepotServiceImpl(DepotRepository repo, DepotMapper mapper, ProductDepotRepository productDepotRepository, WebSocketEventPublisher webSocketEventPublisher) {
        this.depotRepository = repo;
        this.depotMapper = mapper;
        this.productDepotRepository = productDepotRepository;
        this.webSocketEventPublisher = webSocketEventPublisher;
    }

    @Override
    public DepotDTO createDepot(DepotDTO depotDTO) {
        Depot depot = depotMapper.convertToDepot(depotDTO);
        depot.setCountry(resolveCountry(depotDTO.getCountryId()));
        Depot saved = depotRepository.save(depot);
        DepotDTO savedDTO = depotMapper.toDepotDTO(saved);
        webSocketEventPublisher.publishCreateEvent("DEPOT", savedDTO);
        return savedDTO;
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
        existing.setAddress(depotDTO.getAddress());
        existing.setDescription(depotDTO.getDescription());
        existing.setStatus(depotDTO.getStatus());
        if (depotDTO.getCountryId() != null) {
            existing.setCountry(resolveCountry(depotDTO.getCountryId()));
        }
        Depot saved = depotRepository.save(existing);
        DepotDTO updatedDTO = depotMapper.toDepotDTO(saved);
        webSocketEventPublisher.publishUpdateEvent("DEPOT", updatedDTO);
        return updatedDTO;
    }

    @Override
    public void deleteDepot(Long id) {
        Depot depot = depotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Depot not found"));
        long assignedProducts = productDepotRepository.countById_DepotId(id);
        if (assignedProducts > 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete depot '" + depot.getName() + "': " + assignedProducts
                        + " product(s) are assigned to it. Remove the product availability records first."
            );
        }
        depotRepository.delete(depot);
        webSocketEventPublisher.publishDeleteEvent("DEPOT", id);
    }

    private Country resolveCountry(Long countryId) {
        Country country = entityManager.find(Country.class, countryId);
        if (country == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Country not found");
        }
        return country;
    }
} 
