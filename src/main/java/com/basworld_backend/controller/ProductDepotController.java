package com.basworld_backend.controller;

import com.basworld_backend.dto.*;
import com.basworld_backend.service.FilterOptionsService;
import com.basworld_backend.service.ProductDepotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name="Product Depots")
@RestController
@RequestMapping("/api/product-depots")
public class ProductDepotController {

    private final ProductDepotService productDepotService;
    private final FilterOptionsService filterOptionsService;

    public ProductDepotController(ProductDepotService productDepotService, FilterOptionsService filterOptionsService) {
        this.productDepotService = productDepotService;
        this.filterOptionsService = filterOptionsService;
    }

    @Operation(summary = "Create product depot", description = "Used to create product availability for a depot. Sends a CREATED product availability webhook when webhook.product-availability-url is configured.")
    @PostMapping
    public ResponseEntity<ProductAvailabilityDTO> createProductDepot(@Valid @RequestBody ProductDepotCreationDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productDepotService.createProductDepot(dto));
    }

    @Operation(summary = "Fetch product availability", description = "Used to grab a list of product availability records")
    @GetMapping
    public ResponseEntity<List<ProductAvailabilityDTO>> getAllProductAvailability(
            @Parameter(description = "Filter by product name", example = "Volvo")
            @RequestParam(required = false) String name,
            @Parameter(description = "Filter by depot name", example = "Veghel Depot")
            @RequestParam(required = false) String depotName,
            @Parameter(description = "Filter by availability", example = "true")
            @RequestParam(required = false) Boolean available) {

        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setName(name);
        filter.setDepotName(depotName);
        filter.setAvailable(available);

        return ResponseEntity.ok(productDepotService.getFilteredAvailabilityProducts(filter));
    }

    @Operation(summary = "Fetch product depot filter options", description = "Used to grab product depot filter options")
    @GetMapping("/filteroptions")
    public ResponseEntity<ProductFilterOptionsDTO> getProductFilterOptions() {
        return ResponseEntity.ok(filterOptionsService.getFilterOptions());
    }

    @Operation(summary = "Edit product depot", description = "Used to change product availability for a depot. Sends an UPDATED product availability webhook when webhook.product-availability-url is configured.")
    @PutMapping("/{productId}/{depotId}")
    public ResponseEntity<ProductAvailabilityDTO> updateProductDepot(
            @Parameter(description = "Product ID", example = "1")
            @PathVariable Long productId,
            @Parameter(description = "Depot ID", example = "3")
            @PathVariable Long depotId,
            @Valid @RequestBody ProductDepotUpdateDTO dto) {
        return ResponseEntity.ok(productDepotService.updateProductDepotDetails(dto, productId, depotId));
    }

    @Operation(summary = "Delete product depot", description = "Used to delete product availability for a depot. Sends a DELETED product availability webhook when webhook.product-availability-url is configured.")
    @DeleteMapping("/{productId}/{depotId}")
    public ResponseEntity<Void> deleteProductDepot(
            @Parameter(description = "Product ID", example = "1")
            @PathVariable Long productId,
            @Parameter(description = "Depot ID", example = "3")
            @PathVariable Long depotId) {
        productDepotService.deleteProductDepot(productId, depotId);
        return ResponseEntity.noContent().build();
    }
}
