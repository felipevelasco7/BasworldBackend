package com.basworld_backend.service;

import com.basworld_backend.dto.SubcategoryDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SubcategoryService {
    SubcategoryDTO createSubcategory(SubcategoryDTO subcategoryDTO);

    SubcategoryDTO getSubcategoryById(Long id);

    List<SubcategoryDTO> getSubcategoriesByCategoryId(Long categoryId);

    List<SubcategoryDTO> getActiveSubcategoriesByCategoryId(Long categoryId);

    SubcategoryDTO updateSubcategory(Long id, SubcategoryDTO subcategoryDTO);

    void deleteSubcategory(Long id);

    void activateSubcategory(Long id);

    void deactivateSubcategory(Long id);
}