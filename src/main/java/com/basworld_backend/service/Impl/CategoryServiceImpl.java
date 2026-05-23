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
        validateUniqueName(categoryDTO.getName(), categoryDTO.getProductType());
        return categoryMapper.toCategoryDTO(categoryRepository.save(categoryMapper.toCategory(categoryDTO)));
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
        category.setActive(categoryDTO.getIsActive());
        return categoryMapper.toCategoryDTO(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = verifyById(id);
        if (!productRepository.findByCategoryId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete category '" + category.getName() + "': products are assigned to it.");
        }
        categoryRepository.delete(category);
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
