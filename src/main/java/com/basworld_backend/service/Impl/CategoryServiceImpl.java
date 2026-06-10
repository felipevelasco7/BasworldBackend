package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.CategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.mapper.CategoryMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.SubcategoryRepository;
import com.basworld_backend.service.CategoryService;
import com.basworld_backend.service.WebSocketEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ProductRepository productRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper, ProductRepository productRepository, SubcategoryRepository subcategoryRepository, WebSocketEventPublisher webSocketEventPublisher) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.productRepository = productRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.webSocketEventPublisher = webSocketEventPublisher;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        validateUniqueName(categoryDTO.getName(), categoryDTO.getProductType());
        Category saved = categoryRepository.save(categoryMapper.toCategory(categoryDTO));
        CategoryDTO savedDTO = categoryMapper.toCategoryDTO(saved);
        webSocketEventPublisher.publishCreateEvent("CATEGORY", savedDTO);
        return savedDTO;
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        return categoryMapper.toCategoryDTOList(categoryRepository.findAll());
    }

    @Override
    public CategoryDTO getCategoryById(Long id) {
        return categoryMapper.toCategoryDTO(verifyById(id));
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category category = verifyById(id);
        boolean nameChanged = !category.getName().equals(categoryDTO.getName());
        boolean productTypeChanged = !category.getProductType().equals(categoryDTO.getProductType());

        if (nameChanged || productTypeChanged) {
            validateUniqueName(categoryDTO.getName(), categoryDTO.getProductType());
        }

        category.setName(categoryDTO.getName());
        category.setProductType(categoryDTO.getProductType());
        category.setStatus(categoryDTO.getStatus());
        Category updated = categoryRepository.save(category);
        CategoryDTO updatedDTO = categoryMapper.toCategoryDTO(updated);
        webSocketEventPublisher.publishUpdateEvent("CATEGORY", updatedDTO);
        return updatedDTO;
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = verifyById(id);
        long assignedProducts = productRepository.findByCategoryId(id).size();
        if (assignedProducts > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete category '" + category.getName() + "': " + assignedProducts
                            + " product(s) are assigned to it. Move or delete those products first.");
        }
        long assignedSubcategories = subcategoryRepository.countByCategoryId(id);
        if (assignedSubcategories > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete category '" + category.getName() + "': " + assignedSubcategories
                            + " subcategory/subcategories are assigned to it. Delete those subcategories first.");
        }
        categoryRepository.delete(category);
        webSocketEventPublisher.publishDeleteEvent("CATEGORY", id);
    }

    private Category verifyById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found with id: " + id));
    }

    private void validateUniqueName(String name, ProductType productType) {
        categoryRepository.findByNameAndProductType(name, productType)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Category '" + name + "' already exists for product type " + productType);
                });
    }
}
