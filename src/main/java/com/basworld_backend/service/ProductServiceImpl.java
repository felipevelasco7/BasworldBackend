package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.*;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.SubcategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper, CategoryRepository categoryRepository, SubcategoryRepository subcategoryRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Category category = verifyCategoryExists(productDTO.getCategoryId());
        Subcategory subcategory = verifySubcategoryExists(productDTO.getSubcategoryId());
        validateSubcategoryBelongsToCategory(subcategory, category);


        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : Status.DRAFT);
        product.setProductType(productDTO.getProductType());

        product.setCategory(category);
        product.setSubcategory(subcategory);
        return productMapper.toProductDTO(productRepository.save(product));
    }

    //TODO: Unit test this
    @Override
    public List<ProductDTO> getFilteredProducts(ProductFilterDTO filterDTO) {
        List<Product> productList = productRepository.findAll();

        if (filterDTO.getCategoryId() != null) {
            productList.removeIf(p -> !p.getCategory().getId().equals(filterDTO.getCategoryId()));
        }

        if (filterDTO.getSubcategoryId() != null) {
            productList.removeIf(p -> !p.getSubcategory().getId().equals(filterDTO.getSubcategoryId()));
        }

        if (filterDTO.getProductType() != null) {
            productList.removeIf(product -> !product.getProductType().equals(filterDTO.getProductType()));
        }

        if (filterDTO.getStatus() != null) {
            productList.removeIf(product -> !product.getStatus().equals(filterDTO.getStatus()));
        }

        return productList.stream()
                .map(productMapper::toProductDTO)
                .collect(Collectors.toList());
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
        List<Product> products = productRepository.findAll();
        List<ProductDTO> productDTOs = new ArrayList<>();
        for(Product product : products){
            productDTOs.add(productMapper.toProductDTO(product));
        }
        return productDTOs;

    }

    @Override
    public void deleteProduct(Long id) {
        Product product = verifyProductExists(id);
        productRepository.delete(product);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = verifyProductExists(id);
        Category category = verifyCategoryExists(productDTO.getCategoryId());
        Subcategory subcategory = verifySubcategoryExists(productDTO.getSubcategoryId());
        validateSubcategoryBelongsToCategory(subcategory, category);

        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : product.getStatus());
        product.setProductType(productDTO.getProductType());

        product.setCategory(category);
        product.setSubcategory(subcategory);
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product incomingproduct = verifyProductExists(id);
        return productMapper.toProductDTO(incomingproduct);
    }

    @Override
    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        verifyCategoryExists(categoryId);
        List<Product> products = productRepository.findByCategoryId(categoryId);
        List<ProductDTO> productDTOs = new ArrayList<>();
        for (Product product : products) {
            productDTOs.add(productMapper.toProductDTO(product));
        }
        return productDTOs;
    }

    @Override
    public List<ProductDTO> getProductsBySubcategory(Long subcategoryId) {
        verifySubcategoryExists(subcategoryId);
        List<Product> products = productRepository.findBySubcategoryId(subcategoryId);
        List<ProductDTO> productDTOs = new ArrayList<>();
        for (Product product : products) {
            productDTOs.add(productMapper.toProductDTO(product));
        }
        return productDTOs;
    }

    private Product verifyProductExists(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + id
                ));
    }

    private Category verifyCategoryExists(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found with id: " + categoryId
                ));
    }

    private Subcategory verifySubcategoryExists(Long subcategoryId) {
        return subcategoryRepository.findById(subcategoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subcategory not found with id: " + subcategoryId
                ));
    }

    private void validateSubcategoryBelongsToCategory(Subcategory subcategory, Category category) {
        if (!subcategory.getCategory().getId().equals(category.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subcategory with id " + subcategory.getId() +
                            " does not belong to category with id " + category.getId()
            );
        }
    }
}