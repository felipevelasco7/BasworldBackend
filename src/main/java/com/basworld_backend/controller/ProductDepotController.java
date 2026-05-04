package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductAvailabilityDTO;
import com.basworld_backend.dto.ProductDepotCreationDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.service.ProductDepotService;
import com.basworld_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productdepot")
public class ProductDepotController {

    private final ProductDepotService productDepotService;

    public ProductDepotController(ProductDepotService productDepotService) {
        this.productDepotService = productDepotService;
    }

    @PostMapping
    public ProductAvailabilityDTO createProductDepot(@Valid @RequestBody ProductDepotCreationDTO dto) {
        return productDepotService.createProductDepot(dto);
    }

    @PostMapping("/filter")
    public List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(
            @RequestBody ProductFilterDTO filter
    ) {
        return productDepotService.getFilteredAvailabilityProducts(filter);
    }
}
