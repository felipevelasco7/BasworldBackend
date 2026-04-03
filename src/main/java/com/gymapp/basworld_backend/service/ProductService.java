package com.gymapp.basworld_backend.service;

import com.gymapp.basworld_backend.dto.ProductDTO;
import com.gymapp.basworld_backend.entity.Product;
import com.gymapp.basworld_backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public interface ProductService {
    Product createProduct(ProductDTO productDTO);

}
