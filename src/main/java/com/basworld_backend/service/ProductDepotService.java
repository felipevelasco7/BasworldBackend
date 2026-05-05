package com.basworld_backend.service;

import com.basworld_backend.dto.ProductAvailabilityDTO;
import com.basworld_backend.dto.ProductDepotCreationDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductDepotService {
    List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(ProductFilterDTO productFilterDTO);
    ProductAvailabilityDTO createProductDepot(ProductDepotCreationDTO dto);
    List<ProductAvailabilityDTO>  getAllAvailabilityProducts();
}
