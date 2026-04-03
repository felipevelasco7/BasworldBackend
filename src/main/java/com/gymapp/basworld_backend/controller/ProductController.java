package com.gymapp.basworld_backend.controller;

import com.gymapp.basworld_backend.dto.ProductDTO;
import com.gymapp.basworld_backend.entity.Product;
import com.gymapp.basworld_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping( "/createProduct")
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        Product createdProduct= productService.createProduct(productDTO);
        return ResponseEntity.ok(createdProduct);

    }

}
