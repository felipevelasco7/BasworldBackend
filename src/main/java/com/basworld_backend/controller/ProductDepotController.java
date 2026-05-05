package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductAvailabilityDTO;
import com.basworld_backend.dto.ProductDepotCreationDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.service.FilterOptionsService;
import com.basworld_backend.service.ProductDepotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/productdepot")
public class ProductDepotController {

    private final ProductDepotService productDepotService;
    private final FilterOptionsService filterOptionsService;

    public ProductDepotController(ProductDepotService productDepotService, FilterOptionsService filterOptionsService) {
        this.productDepotService = productDepotService;
        this.filterOptionsService = filterOptionsService;
    }

    @GetMapping
    public List<ProductAvailabilityDTO> getAllProductAvailability() {
        return productDepotService.getAllAvailabilityProducts();
    }

    @GetMapping("/filteroptions")
    public ResponseEntity<ProductFilterOptionsDTO> getProductFilterOptions() {
        return ResponseEntity.ok(filterOptionsService.getFilterOptions());
    }

    @PostMapping
    public ProductAvailabilityDTO createProductDepot(@Valid @RequestBody ProductDepotCreationDTO dto) {
        return productDepotService.createProductDepot(dto);
    }

    @PostMapping("/filter")
    public List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(@RequestBody ProductFilterDTO filter) {
        return productDepotService.getFilteredAvailabilityProducts(filter);
    }

    @PutMapping("/{productId}/{depotId}")
    public ProductAvailabilityDTO updateProductDepot(@PathVariable Long productId, @PathVariable Long depotId, @Valid @RequestBody ProductDepotCreationDTO dto) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
    }

    @DeleteMapping("/{productId}/{depotId}")
    public ResponseEntity<String> deleteProductDepot(@PathVariable Long productId, @PathVariable Long depotId, @Valid @RequestBody ProductDepotCreationDTO dto) {
        productDepotService.deleteProductDepot(productId, depotId);
        return ResponseEntity.ok("Product no longer in Depot");
    }
}
