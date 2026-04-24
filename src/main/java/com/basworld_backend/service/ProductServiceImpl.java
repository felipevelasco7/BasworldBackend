package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : ProductStatus.DRAFT);
        // TODO: resolve productType, category, subcategory entities (service layer sprint)
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public List<ProductDTO> getFilteredProducts(ProductFilterDTO filter) {
        List<Product> productList = productRepository.findAll();

        if (filter.getCategoryId() != null) {
            productList.removeIf(p -> p.getCategory() == null || !p.getCategory().getId().equals(filter.getCategoryId()));
        }
        if (filter.getProductTypeId() != null) {
            productList.removeIf(p -> p.getProductType() == null || !p.getProductType().getId().equals(filter.getProductTypeId()));
        }
        if (filter.getStatus() != null) {
            productList.removeIf(p -> !filter.getStatus().equals(p.getStatus()));
        }

        List<ProductDTO> result = new ArrayList<>();
        for (Product product : productList) {
            result.add(productMapper.toProductDTO(product));
        }
        return result;
    }

    @Override
    public ProductFilterOptionsDTO getFilterOptions() {
        ProductFilterOptionsDTO dto = new ProductFilterOptionsDTO();
        dto.setProductTypes(List.of(ProductTypeName.values()));
        dto.setStatuses(List.of(ProductStatus.values()));
        return dto;
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        List<ProductDTO> products = new ArrayList<>();
        for (Product product : productRepository.findAll()) {
            products.add(productMapper.toProductDTO(product));
        }
        return products;
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        productRepository.deleteById(id);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : product.getStatus());
        // TODO: resolve productType, category, subcategory entities (service layer sprint)
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return productMapper.toProductDTO(product);
    }
}
