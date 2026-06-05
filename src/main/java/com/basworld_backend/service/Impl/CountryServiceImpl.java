package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.CountryDTO;
import com.basworld_backend.entity.Country;
import com.basworld_backend.entity.Depot;
import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.mapper.CountryMapper;
import com.basworld_backend.repository.CountryRepository;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.service.CountryService;
import com.basworld_backend.service.WebSocketEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CountryServiceImpl implements CountryService {

    private final CountryRepository repo;
    private final CountryMapper mapper;
    private final DepotRepository depotRepository;
    private final ProductDepotRepository productDepotRepository;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public CountryServiceImpl(CountryRepository repo, CountryMapper mapper, DepotRepository depotRepository, ProductDepotRepository productDepotRepository, WebSocketEventPublisher webSocketEventPublisher) {
        this.repo = repo;
        this.mapper = mapper;
        this.depotRepository = depotRepository;
        this.productDepotRepository = productDepotRepository;
        this.webSocketEventPublisher = webSocketEventPublisher;
    }

    @Override
    public CountryDTO createCountry(CountryDTO dto) {
        repo.findByCode(dto.getCode()).ifPresent(country -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Country code already exists");
        });
        Country saved = repo.save(mapper.toEntity(dto));
        CountryDTO savedDTO = mapper.toDto(saved);
        webSocketEventPublisher.publishCreateEvent("COUNTRY",savedDTO);
        return savedDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CountryDTO> getAllCountries() {
        return repo.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CountryDTO getCountryById(Long id) {
        Country c = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Country not found"));
        return mapper.toDto(c);
    }

    @Override
    public CountryDTO updateCountry(Long id, CountryDTO dto) {
        Country existing = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Country not found"));
        repo.findByCode(dto.getCode())
                .filter(country -> !country.getId().equals(id))
                .ifPresent(country -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Country code already exists");
                });
        existing.setName(dto.getName());
        existing.setCode(dto.getCode());
        existing.setCurrency(dto.getCurrency());
        existing.setStatus(dto.getStatus());
        Country updated = repo.save(existing);
        CountryDTO updatedDTO = mapper.toDto(updated);
        webSocketEventPublisher.publishUpdateEvent("COUNTRY", updatedDTO);
        return updatedDTO;
    }

    @Override
    public void deleteCountry(Long id) {
        Country country = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Country not found"));
        
        List<Depot> depots = depotRepository.findByCountryId(id);
        for (Depot depot : depots) {
            List<ProductDepot> productDepots = productDepotRepository.findById_DepotId(depot.getId());
            if (!productDepots.isEmpty()) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete country: products are still assigned to its depots"
                );
            }
        }
        repo.delete(country);
        webSocketEventPublisher.publishDeleteEvent("COUNTRY", id);
    }
}
