package com.basworld_backend.service;

import com.basworld_backend.dto.ProductAvailabilityDTO;
import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductService {
    ProductDTO createProduct(ProductDTO productDTO);
    List<ProductDTO> getAllProducts();
    List<ProductDTO> getFilteredProducts(ProductFilterDTO productFilterDTO);
    ProductFilterOptionsDTO getFilterOptions();
    List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(ProductFilterDTO productFilterDTO);
    void deleteProduct(Long id);
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    ProductDTO getProductById(Long id);

    List<ProductDTO> getProductsByCategory(Long categoryId);
    List<ProductDTO> getProductsBySubcategory(Long subcategoryId);


}
