package com.basworld_backend.service;

import com.basworld_backend.dto.SubcategoryDTO;

import java.util.List;

public interface SubcategoryService {
    SubcategoryDTO createSubcategory(SubcategoryDTO subcategoryDTO);
    List<SubcategoryDTO> getAllSubcategories();
    SubcategoryDTO getSubcategoryById(Long id);
    SubcategoryDTO updateSubcategory(Long id, SubcategoryDTO subcategoryDTO);
    void deleteSubcategory(Long id);
}
