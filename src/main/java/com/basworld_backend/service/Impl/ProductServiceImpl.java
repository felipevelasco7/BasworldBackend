package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.Subcategory;
import com.basworld_backend.entity.enums.Status;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.ProductSpecification;
import com.basworld_backend.repository.SubcategoryRepository;
import com.basworld_backend.service.ProductService;
import com.basworld_backend.service.WebSocketEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final ProductDepotRepository productDepotRepository;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper, CategoryRepository categoryRepository, SubcategoryRepository subcategoryRepository, ProductDepotRepository productDepotRepository, WebSocketEventPublisher webSocketEventPublisher) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.productDepotRepository = productDepotRepository;
        this.webSocketEventPublisher = webSocketEventPublisher;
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
        Product saved = productRepository.save(product);
        ProductDTO savedDTO = productMapper.toProductDTO(saved);
        webSocketEventPublisher.publishCreateEvent("PRODUCT", savedDTO);
        return savedDTO;
    }

    @Override
    public List<ProductDTO> getFilteredProducts(ProductFilterDTO filter) {
        List<Product> productList = productRepository.findAll(ProductSpecification.filter(filter));
        List<ProductDTO> result = new ArrayList<>();
        for (Product product : productList) {
            result.add(productMapper.toProductDTO(product));
        }
        return result;
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = verifyProductExists(id);
        long assignedDepots = productDepotRepository.countById_ProductId(id);
        if (assignedDepots > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete product '" + product.getName() + "': it is assigned to " + assignedDepots
                            + " depot(s). Remove the product availability records first."
            );
        }
        productRepository.delete(product);
        webSocketEventPublisher.publishDeleteEvent("PRODUCT", id);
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
        Product updated = productRepository.save(product);
        ProductDTO updatedDTO = productMapper.toProductDTO(updated);
        webSocketEventPublisher.publishUpdateEvent("PRODUCT", updatedDTO);
        return updatedDTO;
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product incomingproduct = verifyProductExists(id);
        return productMapper.toProductDTO(incomingproduct);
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
