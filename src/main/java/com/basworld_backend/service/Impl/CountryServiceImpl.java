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

    public CountryServiceImpl(CountryRepository repo, CountryMapper mapper, DepotRepository depotRepository, ProductDepotRepository productDepotRepository) {
        this.repo = repo;
        this.mapper = mapper;
        this.depotRepository = depotRepository;
        this.productDepotRepository = productDepotRepository;
    }

    @Override
    public CountryDTO createCountry(CountryDTO dto) {
        Country saved = repo.save(mapper.toEntity(dto));
        return mapper.toDto(saved);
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
        existing.setName(dto.getName());
        existing.setCode(dto.getCode());
        existing.setCurrency(dto.getCurrency());
        return mapper.toDto(repo.save(existing));
    }

    @Override
    public void deleteCountry(Long id) {
        Country country = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Country not found"));
        
        // Check if any depots in this country have products in stock
        List<Depot> depots = depotRepository.findByCountryId(id);
        for (Depot depot : depots) {
            List<ProductDepot> productDepots = productDepotRepository.findById_DepotId(depot.getId());
            for (ProductDepot pd : productDepots) {
                if (pd.getStockQuantity() != null && pd.getStockQuantity() > 0) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot delete country: products are still in stock at its depots"
                    );
                }
            }
        }
        
        // If no products in stock, proceed with deletion (cascade will handle depot and ProductDepot removal)
        repo.delete(country);
    }
}
