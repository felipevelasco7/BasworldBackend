package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.ProductRepository;
import jdk.jfr.Category;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : Status.DRAFT);
        product.setCategory(productDTO.getCategory());
        product.setProductType(productDTO.getProductType());
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        List<ProductDTO> productDTOList = new ArrayList<>();
        for (Product product : productRepository.findAll()) {
            productDTOList.add(productMapper.toProductDTO(product));
        }
        return productDTOList;
    }

    @Override
    public List<ProductDTO> getProductsFilteredBasic(ProductDTO productDTO) {
        if(productDTO.getProductType() == null){
            return null;
        }
        List<ProductDTO> productDTOList = new ArrayList<>();
        ProductType header = productDTO.getProductType();
        for (Product product : productRepository.findByProductType(header)) {
            productDTOList.add(productMapper.toProductDTO(product));
        }
        return productDTOList;

    }

    @Override
    public List<ProductDTO> getProducts2HeaderBasic(ProductDTO productDTO) {


        return List.of();
    }


}