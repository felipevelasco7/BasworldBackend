package com.gymapp.basworld_backend.service;

import com.gymapp.basworld_backend.dto.ProductDTO;
import com.gymapp.basworld_backend.entity.Product;
import com.gymapp.basworld_backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setActive(productDTO.getActive());
        // TODO productType and change active
        return productRepository.save(product);
    }
}