package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.Subcategory;
import com.basworld_backend.mapper.SubcategoryMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.SubcategoryRepository;
import com.basworld_backend.service.SubcategoryService;
import com.basworld_backend.service.WebSocketEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SubcategoryServiceImpl implements SubcategoryService {

    private final SubcategoryRepository subcategoryRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryMapper subcategoryMapper;
    private final ProductRepository productRepository;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public SubcategoryServiceImpl(SubcategoryRepository subcategoryRepository, CategoryRepository categoryRepository, SubcategoryMapper subcategoryMapper, ProductRepository productRepository, WebSocketEventPublisher webSocketEventPublisher) {
        this.subcategoryRepository = subcategoryRepository;
        this.categoryRepository = categoryRepository;
        this.subcategoryMapper = subcategoryMapper;
        this.productRepository = productRepository;
        this.webSocketEventPublisher = webSocketEventPublisher;
    }

    @Override
    public SubcategoryDTO createSubcategory(SubcategoryDTO subcategoryDTO) {
        Category category = verifyCategoryExists(subcategoryDTO.getCategoryId());
        validateUniqueName(subcategoryDTO.getName(), subcategoryDTO.getCategoryId());

        Subcategory subcategory = subcategoryMapper.toSubcategory(subcategoryDTO);
        subcategory.setCategory(category);
        Subcategory saved = subcategoryRepository.save(subcategory);
        SubcategoryDTO savedDTO = subcategoryMapper.toSubcategoryDTO(saved);
        webSocketEventPublisher.publishCreateEvent("SUBCATEGORY", savedDTO);
        return savedDTO;
    }

    @Override
    public List<SubcategoryDTO> getAllSubcategories() {
        return subcategoryMapper.toSubcategoryDTOList(subcategoryRepository.findAll());
    }

    @Override
    public SubcategoryDTO getSubcategoryById(Long id) {
        return subcategoryMapper.toSubcategoryDTO(verifyById(id));
    }

    @Override
    public SubcategoryDTO updateSubcategory(Long id, SubcategoryDTO subcategoryDTO) {
        Subcategory subcategory = verifyById(id);
        boolean categoryChanged = !subcategory.getCategory().getId().equals(subcategoryDTO.getCategoryId());
        Category category = categoryChanged
                ? verifyCategoryExists(subcategoryDTO.getCategoryId())
                : subcategory.getCategory();

        if (!subcategory.getName().equals(subcategoryDTO.getName()) || categoryChanged) {
            validateUniqueName(subcategoryDTO.getName(), category.getId());
        }

        subcategory.setName(subcategoryDTO.getName());
        subcategory.setStatus(subcategoryDTO.getStatus());
        if (categoryChanged) {
            subcategory.setCategory(category);
        }
        Subcategory updated = subcategoryRepository.save(subcategory);
        SubcategoryDTO updatedDTO = subcategoryMapper.toSubcategoryDTO(updated);
        webSocketEventPublisher.publishUpdateEvent("SUBCATEGORY", updatedDTO);
        return updatedDTO;
    }

    @Override
    public void deleteSubcategory(Long id) {
        Subcategory subcategory = verifyById(id);
        long assignedProducts = productRepository.findBySubcategoryId(id).size();
        if (assignedProducts > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete subcategory '" + subcategory.getName() + "': " + assignedProducts
                            + " product(s) are assigned to it. Move or delete those products first.");
        }
        subcategoryRepository.delete(subcategory);
        webSocketEventPublisher.publishDeleteEvent("SUBCATEGORY", id);
    }

    private Subcategory verifyById(Long id) {
        return subcategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subcategory not found with id: " + id));
    }

    private Category verifyCategoryExists(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found with id: " + categoryId));
    }

    private void validateUniqueName(String name, Long categoryId) {
        subcategoryRepository.findByNameAndCategoryId(name, categoryId)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Subcategory '" + name + "' already exists in this category");
                });
    }
}
