package com.basworld_backend.mapper;

import com.basworld_backend.dto.DepotDTO;
import com.basworld_backend.entity.Depot;
import org.springframework.stereotype.Component;

@Component
public class DepotMapper {

    public DepotDTO toDepotDTO(Depot depot) {
        if (depot == null) return null;

        DepotDTO dto = new DepotDTO();
        dto.setId(depot.getId());
        dto.setName(depot.getName());
        dto.setLocation(depot.getLocation());
        dto.setAddress(depot.getAddress());
        dto.setDescription(depot.getDescription());
        dto.setStatus(depot.getStatus());
        dto.setCreatedAt(depot.getCreatedAt());
        dto.setUpdatedAt(depot.getUpdatedAt());
        dto.setCountryId(depot.getCountry() != null ? depot.getCountry().getId() : null);
        return dto;
    }

    public Depot convertToDepot(DepotDTO dto) {
        if (dto == null) return null;

        Depot depot = new Depot();
        depot.setId(dto.getId());
        depot.setName(dto.getName());
        depot.setLocation(dto.getLocation());
        depot.setAddress(dto.getAddress());
        depot.setDescription(dto.getDescription());
        depot.setStatus(dto.getStatus());
        return depot;
    }
}
