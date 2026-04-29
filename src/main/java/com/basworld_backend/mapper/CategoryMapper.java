package com.basworld_backend.mapper;

import com.basworld_backend.dto.CategoryDTO;
import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.Category;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CategoryMapper {

    private final SubcategoryMapper subcategoryMapper;

    public CategoryMapper(SubcategoryMapper subcategoryMapper) {
        this.subcategoryMapper = subcategoryMapper;
    }

    public CategoryDTO toCategoryDTO(Category category) {
        if (category == null) {
            return null;
        }

        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setProductType(category.getProductType());
        dto.setIsActive(category.getIsActive());

        if (category.getSubcategories() != null) {
            dto.setSubcategories(
                    category.getSubcategories().stream()
                            .map(subcategoryMapper::toSubcategoryDTO)
                            .collect(Collectors.toList())
            );
        }

        return dto;
    }

    public Category toCategory(CategoryDTO dto) {
        if (dto == null) {
            return null;
        }

        Category category = new Category();
        category.setId(dto.getId());
        category.setName(dto.getName());
        category.setProductType(dto.getProductType());
        category.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        return category;
    }

    public List<CategoryDTO> toCategoryDTOList(List<Category> categories) {
        return categories.stream()
                .map(this::toCategoryDTO)
                .collect(Collectors.toList());
    }
}