package com.basworld_backend.service;

import com.basworld_backend.dto.CategoryDTO;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.enums.ProductTypeName;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CategoryService {
    CategoryDTO createCategory(CategoryDTO categoryDTO);

    CategoryDTO getCategoryById(Long id);

    List<CategoryDTO> getAllCategories();

    List<CategoryDTO> getCategoriesByProductType(ProductTypeName productType);

    List<CategoryDTO> getActiveCategories();

    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);

    void deleteCategory(Long id);

    void activateCategory(Long id);

    void deactivateCategory(Long id);
}