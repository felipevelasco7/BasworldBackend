package com.basworld_backend.mapper;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.repository.ProductTypeRepository;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    private final ProductTypeRepository productTypeRepository;

    public ProductMapper(ProductTypeRepository productTypeRepository) {
        this.productTypeRepository = productTypeRepository;
    }

    public ProductDTO toProductDTO(Product product){
        if (product == null) {return null;}

        ProductDTO productDTO=new ProductDTO();
        productDTO.setId(product.getId());
        productDTO.setName(product.getName());
        productDTO.setDescription(product.getDescription());
        productDTO.setStatus(product.getStatus());
        productDTO.setProductTypeId(product.getProductType().getId());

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

        // Fetch the ProductType entity by ID
        ProductType productType = productTypeRepository.findById(productDTO.getProductTypeId())
                .orElseThrow(() -> new RuntimeException("ProductType not found"));
        product.setProductType(productType);


        return product;
    }
}
