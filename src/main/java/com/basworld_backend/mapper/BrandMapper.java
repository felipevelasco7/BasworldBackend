package com.basworld_backend.mapper;

import com.basworld_backend.dto.BrandDTO;
import com.basworld_backend.entity.Brand;
import org.springframework.stereotype.Component;

@Component
public class BrandMapper {

    public BrandDTO toDTO(Brand brand) {
        if (brand == null) {
            return null;
        }

        BrandDTO dto = new BrandDTO();
        dto.setId(brand.getId());
        dto.setName(brand.getName());
        dto.setDescription(brand.getDescription());
        dto.setActive(brand.getActive());

        return dto;
    }

    public Brand toEntity(BrandDTO dto) {
        if (dto == null) {
            return null;
        }

        Brand brand = new Brand();
        brand.setId(dto.getId());
        brand.setName(dto.getName());
        brand.setDescription(dto.getDescription());
        brand.setActive(dto.getActive() != null ? dto.getActive() : true);

        return brand;
    }
}