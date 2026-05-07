package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.CategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.mapper.CategoryMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ProductRepository productRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.productRepository = productRepository;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        validateCategoryNameAndProductType(categoryDTO.getName(), categoryDTO.getProductType());

        Category category = categoryMapper.toCategory(categoryDTO);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toCategoryDTO(saved);
    }

    @Override
    public CategoryDTO getCategoryById(Long id) {
        Category category = verifyById(id);
        return categoryMapper.toCategoryDTO(category);
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categoryMapper.toCategoryDTOList(categories);
    }

    @Override
    public List<CategoryDTO> getCategoriesByProductType(ProductType productType) {
        List<Category> categories = categoryRepository.findByProductType(productType);
        return categoryMapper.toCategoryDTOList(categories);
    }

    @Override
    public List<CategoryDTO> getActiveCategories() {
        List<Category> categories = categoryRepository.findByActive(true);
        return categoryMapper.toCategoryDTOList(categories);
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category category = verifyById(id);
        boolean nameChanged = !category.getName().equals(categoryDTO.getName());
        boolean productTypeChanged = !category.getProductType().equals(categoryDTO.getProductType());

        if (nameChanged || productTypeChanged) {
            validateCategoryNameAndProductType(
                categoryDTO.getName(), 
                categoryDTO.getProductType()  
            );
        }
        category.setName(categoryDTO.getName());
        category.setProductType(categoryDTO.getProductType()); 
        category.setActive(categoryDTO.getIsActive());

        Category updated = categoryRepository.save(category);
        return categoryMapper.toCategoryDTO(updated);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = verifyById(id);
        if (!productRepository.findByCategoryId(id).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete category '" + category.getName() + "': products are assigned to it. Remove them first."
            );
        }
        categoryRepository.delete(category);
    }

    @Override
    public void activateCategory(Long id) {
        Category category = verifyById(id);
        category.setActive(true);
        categoryRepository.save(category);
    }

    @Override
    public void deactivateCategory(Long id) {
        Category category = verifyById(id);
        category.setActive(false);
        categoryRepository.save(category);
    }

    private Category verifyById(Long id){
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found with id: " + id
                ));
    }

    private void validateCategoryNameAndProductType(String name, ProductType productType) {
        categoryRepository.findByNameAndProductType(name, productType)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Category with name '" + name + "' already exists for product type " + productType
                    );
                });
    }
}