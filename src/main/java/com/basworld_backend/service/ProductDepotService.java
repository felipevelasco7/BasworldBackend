package com.basworld_backend.service;

import com.basworld_backend.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductDepotService {
    List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(ProductFilterDTO productFilterDTO);
    ProductAvailabilityDTO createProductDepot(ProductDepotCreationDTO dto);
    List<ProductAvailabilityDTO>  getAllAvailabilityProducts();
    ProductAvailabilityDTO updateProductDepotDetails(ProductDepotUpdateDTO dto, Long productId, Long depotId);
    void deleteProductDepot(Long productId, Long depotId);

}
