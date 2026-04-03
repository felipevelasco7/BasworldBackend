package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import org.springframework.stereotype.Service;

@Service
public interface ProductService {
    Product createProduct(ProductDTO productDTO);

}
