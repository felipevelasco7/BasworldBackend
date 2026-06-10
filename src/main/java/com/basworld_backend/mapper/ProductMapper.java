package com.basworld_backend.mapper;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductDTO toProductDTO(Product product){
        if (product == null) {return null;}

        ProductDTO productDTO=new ProductDTO();
        productDTO.setId(product.getId());
        productDTO.setName(product.getName());
        productDTO.setDescription(product.getDescription());
        productDTO.setStatus(product.getStatus());
        productDTO.setProductType(product.getProductType());

        if (product.getCategory() != null) {
            productDTO.setCategoryId(product.getCategory().getId());
            productDTO.setCategoryName(product.getCategory().getName());
        }

        if (product.getSubcategory() != null) {
            productDTO.setSubcategoryId(product.getSubcategory().getId());
            productDTO.setSubcategoryName(product.getSubcategory().getName());
        }
        return productDTO;
    }


}
