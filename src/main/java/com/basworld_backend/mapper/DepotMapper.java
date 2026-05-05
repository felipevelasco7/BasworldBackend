package com.basworld_backend.mapper;

import com.basworld_backend.dto.DepotDTO;
import com.basworld_backend.entity.Depot;
import org.springframework.stereotype.Component;

@Component
public class DepotMapper {

    public DepotDTO toDepotDTO(Depot depot) {
        DepotDTO depotDTO = new DepotDTO();
        depotDTO.setId(depot.getId());
        depotDTO.setName(depot.getName());
        depotDTO.setLocation(depot.getLocation());
        depotDTO.setDescription(depot.getDescription());
        depotDTO.setCreatedAt(depot.getCreatedAt());
        depotDTO.setUpdatedAt(depot.getUpdatedAt());
        depotDTO.setCountryId(depot.getCountry() != null ? depot.getCountry().getId() : null);
        return depotDTO;
    }

    public Depot convertToDepot(DepotDTO depotDTO) {
        Depot depot = new Depot();
        depot.setId(depotDTO.getId());
        depot.setName(depotDTO.getName());
        depot.setLocation(depotDTO.getLocation());
        depot.setDescription(depotDTO.getDescription());
        return depot;
    }
}
