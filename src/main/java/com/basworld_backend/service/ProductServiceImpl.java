package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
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

//    public List<ProductDTO> getProductsFilteredBasic(ProductDTO productDTO) {
//        if(productDTO.getProductType() == null){
//            return null;
//        }
//        List<ProductDTO> productDTOList = new ArrayList<>();
//        ProductType header = productDTO.getProductType();
//        for (Product product : productRepository.findByProductType(header)) {
//            productDTOList.add(productMapper.toProductDTO(product));
//        }
//        return productDTOList;
//
//    }

    //TODO: Unit test this
    @Override
    public List<ProductDTO> getFilteredProducts(ProductFilterDTO productFilterDTO) {
        List<Product> productList = productRepository.findAll();
        String possibleCategory = productFilterDTO.getCategory();
        ProductType possibleProductType = productFilterDTO.getProductType();
        Status possibleStatus = productFilterDTO.getStatus();

        if(possibleCategory != null) {
            productList.removeIf(product -> !product.getCategory().equals(possibleCategory));
        }
        if(possibleProductType != null) {
            productList.removeIf(product -> !product.getProductType().equals(possibleProductType));
        }

        if(possibleStatus != null) {
            productList.removeIf(product -> !product.getStatus().equals(possibleStatus));
        }

        List<ProductDTO> filteredList = new ArrayList<>();
        for (Product product : productList){
            filteredList.add(productMapper.toProductDTO(product));
        }

        return filteredList;
    }

    @Override
    public ProductFilterOptionsDTO getFilterOptions() {
        ProductFilterOptionsDTO productFilterOptionsDTO = new ProductFilterOptionsDTO();

        List<ProductType> productTypeList = List.of(ProductType.values());
        List<Status> statusList = List.of((Status.values()));

        productFilterOptionsDTO.setProductTypes(productTypeList);
        productFilterOptionsDTO.setStatuses(statusList);

        return productFilterOptionsDTO;
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        List<ProductDTO> products = new ArrayList<>();
        for(Product product : productRepository.findAll()){
            products.add(productMapper.toProductDTO(product));
        }
        return products;

    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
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
        product.setCategory(productDTO.getCategory());
        product.setProductType(productDTO.getProductType());
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product incomingproduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return productMapper.toProductDTO(incomingproduct);

    }

}