package com.basworld_backend.controller;

import com.basworld_backend.dto.*;
import com.basworld_backend.service.FilterOptionsService;
import com.basworld_backend.service.ProductDepotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-depots")
public class ProductDepotController {

    private final ProductDepotService productDepotService;
    private final FilterOptionsService filterOptionsService;

    public ProductDepotController(ProductDepotService productDepotService, FilterOptionsService filterOptionsService) {
        this.productDepotService = productDepotService;
        this.filterOptionsService = filterOptionsService;
    }

    @PostMapping
    public ResponseEntity<ProductAvailabilityDTO> createProductDepot(@Valid @RequestBody ProductDepotCreationDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productDepotService.createProductDepot(dto));
    }

    @GetMapping
    public ResponseEntity<List<ProductAvailabilityDTO>> getAllProductAvailability(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String depotName,
            @RequestParam(required = false) Boolean available) {

        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setName(name);
        filter.setDepotName(depotName);
        filter.setAvailable(available);

        return ResponseEntity.ok(productDepotService.getFilteredAvailabilityProducts(filter));
    }

    @GetMapping("/filteroptions")
    public ResponseEntity<ProductFilterOptionsDTO> getProductFilterOptions() {
        return ResponseEntity.ok(filterOptionsService.getFilterOptions());
    }

    @PutMapping("/{productId}/{depotId}")
    public ResponseEntity<ProductAvailabilityDTO> updateProductDepot(
            @PathVariable Long productId,
            @PathVariable Long depotId,
            @Valid @RequestBody ProductDepotUpdateDTO dto) {
        return ResponseEntity.ok(productDepotService.updateProductDepotDetails(dto, productId, depotId));
    }

    @DeleteMapping("/{productId}/{depotId}")
    public ResponseEntity<Void> deleteProductDepot(@PathVariable Long productId, @PathVariable Long depotId) {
        productDepotService.deleteProductDepot(productId, depotId);
        return ResponseEntity.noContent().build();
    }
}
