package com.basworld_backend.mapper;

import com.basworld_backend.dto.SupplierDTO;
import com.basworld_backend.entity.Supplier;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper {

    public SupplierDTO toDTO(Supplier supplier) {
        if (supplier == null) {
            return null;
        }

        SupplierDTO dto = new SupplierDTO();
        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setDescription(supplier.getDescription());
        dto.setActive(supplier.getActive());

        return dto;
    }

    public Supplier toEntity(SupplierDTO dto) {
        if (dto == null) {
            return null;
        }

        Supplier supplier = new Supplier();
        supplier.setId(dto.getId());
        supplier.setName(dto.getName());
        supplier.setDescription(dto.getDescription());
        supplier.setActive(dto.getActive() != null ? dto.getActive() : true);

        return supplier;
    }
}