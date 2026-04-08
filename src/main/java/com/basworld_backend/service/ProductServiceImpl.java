package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.Status;
import com.basworld_backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : Status.DRAFT);
        product.setCategory(productDTO.getCategory());
        product.setProductType(productDTO.getProductType());
        return productRepository.save(product);
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setStatus(product.getStatus());
        dto.setProductType(product.getProductType());
        dto.setCategory(product.getCategory());
        return dto;
    }
}