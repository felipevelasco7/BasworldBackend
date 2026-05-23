package com.basworld_backend.mapper;

import com.basworld_backend.dto.CountryDTO;
import com.basworld_backend.entity.Country;
import org.springframework.stereotype.Component;

@Component
public class CountryMapper {

    public CountryDTO toDto(Country c) {
        if (c == null) return null;
        CountryDTO dto = new CountryDTO();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setCode(c.getCode());
        dto.setCurrency(c.getCurrency());
        dto.setStatus(c.getStatus());
        return dto;
    }

    public Country toEntity(CountryDTO dto) {
        if (dto == null) return null;
        Country c = new Country();
        c.setId(dto.getId());
        c.setName(dto.getName());
        c.setCode(dto.getCode());
        c.setCurrency(dto.getCurrency());
        c.setStatus(dto.getStatus());
        return c;
    }
}
