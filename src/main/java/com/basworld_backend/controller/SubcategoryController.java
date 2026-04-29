package com.basworld_backend.controller;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.service.SubcategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories/{categoryId}/subcategories")
public class SubcategoryController {

    private final SubcategoryService subcategoryService;

    public SubcategoryController(SubcategoryService subcategoryService) {
        this.subcategoryService = subcategoryService;
    }

    @PostMapping
    public ResponseEntity<SubcategoryDTO> createSubcategory(@PathVariable Long categoryId, @Valid @RequestBody SubcategoryDTO subcategoryDTO) {
        subcategoryDTO.setCategoryId(categoryId);
        SubcategoryDTO created = subcategoryService.createSubcategory(subcategoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubcategoryDTO> getSubcategoryById(@PathVariable Long id, @PathVariable Long categoryId) {
        SubcategoryDTO subcategory = subcategoryService.getSubcategoryById(id);
        return ResponseEntity.ok(subcategory);
    }

    @GetMapping
    public ResponseEntity<List<SubcategoryDTO>> getSubcategoriesByCategoryId(@RequestParam Long categoryId) {
        List<SubcategoryDTO> subcategories = subcategoryService.getSubcategoriesByCategoryId(categoryId);
        return ResponseEntity.ok(subcategories);
    }

    /**
     * GET /subcategories/active?categoryId=1 - Get active subcategories by category ID
     */
    @GetMapping("/active")
    public ResponseEntity<List<SubcategoryDTO>> getActiveSubcategoriesByCategoryId(@RequestParam Long categoryId) {
        List<SubcategoryDTO> subcategories = subcategoryService.getActiveSubcategoriesByCategoryId(categoryId);
        return ResponseEntity.ok(subcategories);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubcategoryDTO> updateSubcategory(
            @PathVariable Long id,
            @Valid @RequestBody SubcategoryDTO subcategoryDTO) {
        SubcategoryDTO updated = subcategoryService.updateSubcategory(id, subcategoryDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubcategory(@PathVariable Long id) {
        subcategoryService.deleteSubcategory(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activateSubcategory(@PathVariable Long id) {
        subcategoryService.activateSubcategory(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateSubcategory(@PathVariable Long id) {
        subcategoryService.deactivateSubcategory(id);
        return ResponseEntity.noContent().build();
    }
}