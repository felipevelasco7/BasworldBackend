package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;


import java.util.List;


public interface ProductService {
    ProductDTO createProduct(ProductDTO productDTO);
    List<ProductDTO> getAllProducts();
    List<ProductDTO> getFilteredProducts(ProductFilterDTO productFilterDTO);
    void deleteProduct(Long id);
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    ProductDTO getProductById(Long id);

    List<ProductDTO> getProductsByCategory(Long categoryId);
    List<ProductDTO> getProductsBySubcategory(Long subcategoryId);


}
