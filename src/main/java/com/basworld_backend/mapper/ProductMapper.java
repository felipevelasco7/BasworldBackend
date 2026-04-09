package com.basworld_backend.mapper;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import org.springframework.stereotype.Component;


@Component
public class ProductMapper {

    public ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setStatus(product.getStatus());
        dto.setProductType(product.getProductType());
        dto.setCategory(product.getCategory());
        return dto;
    }

    public Product convertToEntity(ProductDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setStatus(dto.getStatus());
        product.setProductType(dto.getProductType());
        product.setCategory(dto.getCategory());
        return product;
    }

}
