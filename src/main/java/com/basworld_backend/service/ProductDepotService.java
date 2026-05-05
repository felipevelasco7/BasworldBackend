package com.basworld_backend.service;

import com.basworld_backend.dto.ProductAvailabilityDTO;
import com.basworld_backend.dto.ProductDepotCreationDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
public interface ProductDepotService {
    List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(ProductFilterDTO productFilterDTO);
    ProductAvailabilityDTO createProductDepot(ProductDepotCreationDTO dto);
    List<ProductAvailabilityDTO>  getAllAvailabilityProducts();
    ProductAvailabilityDTO updateProductDepot(Long productId, Long depotId);
    ProductAvailabilityDTO deleteProductDepot(Long productId, Long depotId);

}
