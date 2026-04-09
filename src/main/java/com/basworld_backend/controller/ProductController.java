package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import com.basworld_backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping( "/create")
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        Product createdProduct= productService.createProduct(productDTO);
        return ResponseEntity.ok(createdProduct);

    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts(){
        return ResponseEntity.ok(productService.getAllProducts());
    }

}
