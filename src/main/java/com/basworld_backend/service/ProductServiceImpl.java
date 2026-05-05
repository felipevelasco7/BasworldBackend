package com.basworld_backend.service;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import com.basworld_backend.entity.*;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.*;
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
    private final ProductTypeRepository productTypeRepository;

    public ProductServiceImpl(ProductTypeRepository productTypeRepository, ProductRepository productRepository, ProductMapper productMapper, CategoryRepository categoryRepository, SubcategoryRepository subcategoryRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.productTypeRepository =  productTypeRepository;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Category category = verifyCategoryExists(productDTO.getCategoryId());
        Subcategory subcategory = verifySubcategoryExists(productDTO.getSubcategoryId());
        validateSubcategoryBelongsToCategory(subcategory, category);


        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : ProductStatus.DRAFT);
        product.setProductType(productTypeRepository.getReferenceById(productDTO.getProductTypeId()));
        //product.setProductType.(productDTO.getProductTypeId());

        product.setCategory(category);
        product.setSubcategory(subcategory);
        return productMapper.toProductDTO(productRepository.save(product));
    }

//    @Override
//    public List<ProductDTO> getFilteredProducts(ProductFilterDTO filterDTO) {
//        return productRepository.findAll(ProductSpecification.filter(filterDTO))
//                .stream()
//                .map(productMapper::toProductDTO)
//                .collect(Collectors.toList());
//    }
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

//    @Override
//    public ProductFilterOptionsDTO getFilterOptions() {
//        return new ProductFilterOptionsDTO(
//                Arrays.asList(ProductType.values()),
//                Arrays.asList(Status.values()),
//                categoryRepository.findByIsActive(true)
//                        .stream()
//                        .map(Category::getName)
//                        .collect(Collectors.toList()),
//                subcategoryRepository.findAll()
//                        .stream()
//                        .filter(Subcategory::getIsActive)
//                        .map(Subcategory::getName)
//                        .collect(Collectors.toList())
//        );
//    }
     @Override
    public ProductFilterOptionsDTO getFilterOptions() {
        ProductFilterOptionsDTO dto = new ProductFilterOptionsDTO();
        dto.setProductTypes(List.of(ProductTypeName.values()));
        dto.setStatuses(List.of(ProductStatus.values()));
        return dto;
    }

//    @Override
//    public List<ProductDTO> getAllProducts2() {
//        return productRepository.findAll()
//                .stream()
//                .map(productMapper::toProductDTO)
//                .collect(Collectors.toList());
//    }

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
        product.setProductType(productTypeRepository.getReferenceById(productDTO.getProductTypeId()));
        //???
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
