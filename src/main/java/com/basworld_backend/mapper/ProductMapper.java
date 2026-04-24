package com.basworld_backend.mapper;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductDTO toProductDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setStatus(product.getStatus());
        dto.setProductTypeId(product.getProductType() != null ? product.getProductType().getId() : null);
        dto.setCategoryId(product.getCategory() != null ? product.getCategory().getId() : null);
        dto.setSubcategoryId(product.getSubcategory() != null ? product.getSubcategory().getId() : null);
        return dto;
    }

    public Product convertToProduct(ProductDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setStatus(dto.getStatus());
        // productType, category, subcategory resolved via repositories in the service layer sprint
        return product;
    }
}
