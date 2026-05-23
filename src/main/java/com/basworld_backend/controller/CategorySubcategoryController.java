package com.basworld_backend.controller;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.enums.Status;
import com.basworld_backend.service.SubcategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories/{categoryId}/subcategories")
public class CategorySubcategoryController {

    private final SubcategoryService subcategoryService;

    public CategorySubcategoryController(SubcategoryService subcategoryService) {
        this.subcategoryService = subcategoryService;
    }

    @PostMapping
    public ResponseEntity<SubcategoryDTO> createSubcategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody SubcategoryDTO subcategoryDTO
    ) {
        subcategoryDTO.setCategoryId(categoryId);

        SubcategoryDTO created = subcategoryService.createSubcategory(subcategoryDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<SubcategoryDTO>> getSubcategoriesByCategoryId(
            @PathVariable Long categoryId,
            @RequestParam(required = false) Status status
    ) {
        List<SubcategoryDTO> subcategories;

        if (status == null) {
            subcategories = subcategoryService.getSubcategoriesByCategoryId(categoryId);
        } else {
            subcategories = subcategoryService.getSubcategoriesByCategoryIdAndStatus(categoryId, status);
        }

        return ResponseEntity.ok(subcategories);
    }
}
