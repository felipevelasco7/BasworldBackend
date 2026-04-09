package com.basworld_backend.controller;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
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

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping( "/create")
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO createdProduct= productService.createProduct(productDTO);
        return ResponseEntity.ok(createdProduct);

    }

    //Temporary, wanna see it work only
    @GetMapping("/filter")
    public ResponseEntity<List<ProductDTO>> getProductsFiltered(
            @RequestParam(required = false) ProductType productType,
            @RequestParam(required = false) Status status
    ) {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setProductType(productType);
        productDTO.setStatus(status);

        return ResponseEntity.ok(productService.getProductsFilteredBasic(productDTO));
    }



    //todo: add getmapping for the filtering. need 2 methods

}
