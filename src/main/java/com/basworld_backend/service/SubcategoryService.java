package com.basworld_backend.service;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.enums.Status;

import java.util.List;

public interface SubcategoryService {
    SubcategoryDTO createSubcategory(SubcategoryDTO subcategoryDTO);

    SubcategoryDTO getSubcategoryById(Long id);

    List<SubcategoryDTO> getSubcategoriesByCategoryId(Long categoryId);

    List<SubcategoryDTO> getSubcategoriesByCategoryIdAndStatus(Long categoryId, Status status);

    SubcategoryDTO updateSubcategory(Long id, SubcategoryDTO subcategoryDTO);

    void deleteSubcategory(Long id);

    void updateSubcategoryStatus(Long id, Status status);
}