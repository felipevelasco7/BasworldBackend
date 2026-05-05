package com.basworld_backend.service;

import com.basworld_backend.dto.CountryDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CountryService {
    CountryDTO createCountry(CountryDTO dto);
    List<CountryDTO> getAllCountries();
    CountryDTO getCountryById(Long id);
    CountryDTO updateCountry(Long id, CountryDTO dto);
    void deleteCountry(Long id);
}
