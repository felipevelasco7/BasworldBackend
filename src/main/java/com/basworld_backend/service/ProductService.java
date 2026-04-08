package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductService {
    ProductDTO createProduct(ProductDTO productDTO);
    List<ProductDTO> getAllProducts();
    List<ProductDTO> getProductsFilteredBasic(ProductDTO productDTO);
    List<ProductDTO> getProducts2HeaderBasic(ProductDTO productDTO);

}
