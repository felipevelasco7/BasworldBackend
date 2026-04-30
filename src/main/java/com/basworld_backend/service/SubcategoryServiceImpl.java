package com.basworld_backend.service;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.Subcategory;
import com.basworld_backend.mapper.SubcategoryMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.SubcategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SubcategoryServiceImpl implements SubcategoryService {

    private final SubcategoryRepository subcategoryRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryMapper subcategoryMapper;

    public SubcategoryServiceImpl(SubcategoryRepository subcategoryRepository, CategoryRepository categoryRepository,SubcategoryMapper subcategoryMapper) {
        this.subcategoryRepository = subcategoryRepository;
        this.categoryRepository = categoryRepository;
        this.subcategoryMapper = subcategoryMapper;
    }

    @Override
    public SubcategoryDTO createSubcategory(SubcategoryDTO subcategoryDTO) {
        Category category = verifyCategoryExists(subcategoryDTO.getCategoryId());
        validateSubcategoryNameAndCategory(subcategoryDTO.getName(), subcategoryDTO.getCategoryId());

        Subcategory subcategory = subcategoryMapper.toSubcategory(subcategoryDTO);
        subcategory.setCategory(category);

        Subcategory saved = subcategoryRepository.save(subcategory);
        return subcategoryMapper.toSubcategoryDTO(saved);
    }

    @Override
    public SubcategoryDTO getSubcategoryById(Long id) {
        Subcategory subcategory = verifySubcategoryExists(id);
        return subcategoryMapper.toSubcategoryDTO(subcategory);
    }

    @Override
    public List<SubcategoryDTO> getSubcategoriesByCategoryId(Long categoryId) {
        verifyCategoryExists(categoryId);
        List<Subcategory> subcategories = subcategoryRepository.findByCategoryId(categoryId);
        return subcategoryMapper.toSubcategoryDTOList(subcategories);
    }

    @Override
    public List<SubcategoryDTO> getActiveSubcategoriesByCategoryId(Long categoryId) {
        verifyCategoryExists(categoryId);
        List<Subcategory> subcategories = subcategoryRepository.findByCategoryIdAndIsActiveTrue(categoryId);
        return subcategoryMapper.toSubcategoryDTOList(subcategories);
    }

    @Override
    public SubcategoryDTO updateSubcategory(Long id, SubcategoryDTO subcategoryDTO) {
        Subcategory subcategory = verifySubcategoryExists(id);
        boolean categoryChanged = !subcategory.getCategory().getId().equals(subcategoryDTO.getCategoryId());
        Category newCategory = subcategory.getCategory();
        
        if (categoryChanged) {
            newCategory = verifyCategoryExists(subcategoryDTO.getCategoryId());
        }
        if (!subcategory.getName().equals(subcategoryDTO.getName())) {
            validateSubcategoryNameAndCategory(subcategoryDTO.getName(), newCategory.getId());
        }

        subcategory.setName(subcategoryDTO.getName());
        subcategory.setIsActive(subcategoryDTO.getIsActive());
        
        if (categoryChanged) {
            subcategory.setCategory(newCategory);
        }
        
        Subcategory updated = subcategoryRepository.save(subcategory);
        return subcategoryMapper.toSubcategoryDTO(updated);
    }

    @Override
    public void deleteSubcategory(Long id) {
        Subcategory subcategory = verifySubcategoryExists(id);
        subcategoryRepository.delete(subcategory);
    }

    @Override
    public void activateSubcategory(Long id) {
        Subcategory subcategory = verifySubcategoryExists(id);
        subcategory.setIsActive(true);
        subcategoryRepository.save(subcategory);
    }

    @Override
    public void deactivateSubcategory(Long id) {
        Subcategory subcategory = verifySubcategoryExists(id);
        subcategory.setIsActive(false);
        subcategoryRepository.save(subcategory);
    }

    private Category verifyCategoryExists(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found with id: " + categoryId
                ));
    }

    private Subcategory verifySubcategoryExists(Long id){
        return subcategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subcategory not found with id: " + id
                ));
    }

    private void validateSubcategoryNameAndCategory(String name, Long categoryId) {
        subcategoryRepository.findByNameAndCategoryId(name, categoryId)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Subcategory with name '" + name + "' already exists in this category"
                    );
                });
    }

}