package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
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

    @GetMapping()
    public ResponseEntity<List<ProductDTO>> getProducts() {

        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/filter")
    public ResponseEntity<List<ProductDTO>> getProductsFiltered(@Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.getProductsFilteredBasic(productDTO));
    }

    //todo: add getmapping for the filtering. need 2 methods

}
