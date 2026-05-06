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

    /**
     * GET /products?subcategoryId=10
     * GET /products?categoryId=5
     * GET /products?categoryId=5&subcategoryId=10
     * GET /products?productType=PHYSICAL&status=PUBLISHED&categoryId=5
     */
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String subcategoryName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long subcategoryId,
            @RequestParam(required = false) ProductType productType,
            @RequestParam(required = false) ProductStatus status) {

        ProductFilterDTO filterDTO = new ProductFilterDTO();
        filterDTO.setName(name);
        filterDTO.setCategoryId(categoryId);
        filterDTO.setProductType(productType);
        filterDTO.setStatus(status);

        return ResponseEntity.ok(productService.getFilteredProducts(filterDTO));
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

    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Long categoryId) {
        List<ProductDTO> products = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/by-subcategory/{subcategoryId}")
    public ResponseEntity<List<ProductDTO>> getProductsBySubcategory(@PathVariable Long subcategoryId) {
        List<ProductDTO> products = productService.getProductsBySubcategory(subcategoryId);
        return ResponseEntity.ok(products);
    }

}
