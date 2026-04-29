package com.basworld_backend.mapper;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Setter
@Getter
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

    public Product convertToProduct(ProductDTO productDTO){
        if (productDTO == null) {
            return null;
        }
        Product product=new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus());
        product.setProductType(productDTO.getProductType());

        return product;
    }

}
