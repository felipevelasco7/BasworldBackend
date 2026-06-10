package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.enums.Status;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.service.FilterOptionsService;
import com.basworld_backend.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name="Products")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final FilterOptionsService filterOptionsService;

    public ProductController(ProductService productService, FilterOptionsService filterOptionsService) {
        this.productService = productService;
        this.filterOptionsService = filterOptionsService;
    }

    @Operation(summary = "Create product", description = "Used to create a product")
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(productDTO));
    }

    @Operation(summary = "Fetch products", description = "Used to grab a list of existing products")
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts(
            @Parameter(description = "Filter by product name", example = "Volvo")
            @RequestParam(required = false) String name,
            @Parameter(description = "Filter by category name", example = "Trucks")
            @RequestParam(required = false) String categoryName,
            @Parameter(description = "Filter by subcategory name", example = "Tractor units")
            @RequestParam(required = false) String subcategoryName,
            @Parameter(description = "Filter by category ID", example = "1")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Filter by subcategory ID", example = "2")
            @RequestParam(required = false) Long subcategoryId,
            @Parameter(description = "Filter by product type", example = "PHYSICAL")
            @RequestParam(required = false) ProductType productType,
            @Parameter(description = "Filter by product status", example = "ACTIVE")
            @RequestParam(required = false) Status status) {

        ProductFilterDTO filterDTO = new ProductFilterDTO();
        filterDTO.setName(name);
        filterDTO.setCategoryId(categoryId);
        filterDTO.setCategoryName(categoryName);
        filterDTO.setSubcategoryName(subcategoryName);
        filterDTO.setSubcategoryId(subcategoryId);
        filterDTO.setProductType(productType);
        filterDTO.setStatus(status);

        return ResponseEntity.ok(productService.getFilteredProducts(filterDTO));
    }

    @Operation(summary = "Fetch product filter options", description = "Used to grab product filter options")
    @GetMapping("/filteroptions")
    public ResponseEntity<ProductFilterOptionsDTO> getProductFilterOptions() {
        return ResponseEntity.ok(filterOptionsService.getFilterOptions());
    }

    @Operation(summary = "Fetch a specific product", description = "Used to grab a specific product")
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @Operation(summary = "Edit product", description = "Used to change a product")
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.updateProduct(id, productDTO));
    }

    @Operation(summary = "Delete product", description = "Used to delete a product")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
