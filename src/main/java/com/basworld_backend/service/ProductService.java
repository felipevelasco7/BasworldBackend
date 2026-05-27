package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;

import java.util.List;

public interface ProductService {
    ProductDTO createProduct(ProductDTO productDTO);
    List<ProductDTO> getFilteredProducts(ProductFilterDTO productFilterDTO);
    ProductDTO getProductById(Long id);
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    void deleteProduct(Long id);
}
