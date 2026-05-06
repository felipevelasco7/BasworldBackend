package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.Depot;
import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.service.FilterOptionsService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FilterOptionsServiceImpl implements FilterOptionsService {

    private final DepotRepository depotRepository;

    public FilterOptionsServiceImpl(DepotRepository depotRepository) {
        this.depotRepository = depotRepository;
    }

    @Override
    public ProductFilterOptionsDTO getFilterOptions() {
        ProductFilterOptionsDTO dto = new ProductFilterOptionsDTO();

        dto.setProductTypes(List.of(ProductType.values()));
        dto.setStatuses(List.of(ProductStatus.values()));

        List<Depot> depots = depotRepository.findAll();
        List<String> depotNames = new ArrayList<>();

        for (Depot depot : depots) {
            if (depot.getName() != null && !depotNames.contains(depot.getName())) {
                depotNames.add(depot.getName());
            }
        }

        dto.setDepots(depotNames);
        dto.setAvailability(List.of("true", "false"));
        dto.setOfferingModes(List.of(OfferingMode.values()));

        return dto;
    }
}
