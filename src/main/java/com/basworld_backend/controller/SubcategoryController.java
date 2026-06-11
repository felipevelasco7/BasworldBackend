package com.basworld_backend.controller;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.service.SubcategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name="Subcategories")
@RestController
@RequestMapping("/api/subcategories")
public class SubcategoryController {

    private final SubcategoryService subcategoryService;

    public SubcategoryController(SubcategoryService subcategoryService) {
        this.subcategoryService = subcategoryService;
    }

    @Operation(summary = "Create subcategory", description = "Used to create a subcategory")
    @PostMapping
    public ResponseEntity<SubcategoryDTO> createSubcategory(@Valid @RequestBody SubcategoryDTO subcategoryDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subcategoryService.createSubcategory(subcategoryDTO));
    }

    @Operation(summary = "Fetch subcategories", description = "Used to grab a list of existing subcategories")
    @GetMapping
    public ResponseEntity<List<SubcategoryDTO>> getAllSubcategories() {
        return ResponseEntity.ok(subcategoryService.getAllSubcategories());
    }

    @Operation(summary = "Fetch a specific subcategory", description = "Used to grab a specific subcategory")
    @GetMapping("/{id}")
    public ResponseEntity<SubcategoryDTO> getSubcategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(subcategoryService.getSubcategoryById(id));
    }

    @Operation(summary = "Edit subcategory", description = "Used to change a subcategory")
    @PutMapping("/{id}")
    public ResponseEntity<SubcategoryDTO> updateSubcategory(@PathVariable Long id, @Valid @RequestBody SubcategoryDTO subcategoryDTO) {
        return ResponseEntity.ok(subcategoryService.updateSubcategory(id, subcategoryDTO));
    }

    @Operation(summary = "Delete subcategory", description = "Used to delete a subcategory")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubcategory(@PathVariable Long id) {
        subcategoryService.deleteSubcategory(id);
        return ResponseEntity.noContent().build();
    }
}
