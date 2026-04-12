package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
import com.basworld_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping( "/create")
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO createdProduct= productService.createProduct(productDTO);
        return ResponseEntity.ok(createdProduct);

    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts(){
        return ResponseEntity.ok(productService.getAllProducts());
    }

    //Temporary, want to see it work only
    @GetMapping("/filter")
    public ResponseEntity<List<ProductDTO>> getProductsFiltered(
            @RequestParam(required = false) ProductType productType,
            @RequestParam(required = false) Status status
    ) {
        ProductFilterDTO productFDTO = new ProductFilterDTO();
        productFDTO.setProductType(productType);
        productFDTO.setStatus(status);

        return ResponseEntity.ok(productService.getFilteredProducts(productFDTO));
    }

    @GetMapping("/filteroptions")
    public ResponseEntity<ProductFilterOptionsDTO>  getProductFilterOptions(){
        return ResponseEntity.ok(productService.getFilterOptions());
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
