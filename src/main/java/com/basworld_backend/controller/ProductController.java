package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.service.FilterOptionsService;
import com.basworld_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final FilterOptionsService filterOptionsService;

    @Autowired
    public ProductController(ProductService productService, FilterOptionsService filterOptionsService) {
        this.productService = productService;
        this.filterOptionsService = filterOptionsService;
    }

    @PostMapping("/create")
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.createProduct(productDTO));
    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/filter")
    public ResponseEntity<List<ProductDTO>> getProductsFiltered(
            @RequestParam(required = false) ProductType productType,
            @RequestParam(required = false) ProductStatus status
    ) {
        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setProductType(productType);
        filter.setStatus(status);
        return ResponseEntity.ok(productService.getFilteredProducts(filter));
    }

    @GetMapping("/filteroptions")
    public ResponseEntity<ProductFilterOptionsDTO> getProductFilterOptions() {
        return ResponseEntity.ok(filterOptionsService.getFilterOptions());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.updateProduct(id, productDTO));
    }
}
