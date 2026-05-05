package com.basworld_backend.controller;

import com.basworld_backend.dto.CategoryDTO;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.enums.ProductTypeName;
import com.basworld_backend.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    private CategoryController categoryController;
    private CategoryDTO categoryDTO;

    @BeforeEach
    void setUp() {
        categoryController = new CategoryController(categoryService);

        categoryDTO = new CategoryDTO();
        categoryDTO.setId(1L);
        categoryDTO.setName("Electronics");
        categoryDTO.setProductType(ProductTypeName.PHYSICAL);
        categoryDTO.setIsActive(true);
    }

    @Test
    void testCreateCategory() {
        when(categoryService.createCategory(any())).thenReturn(categoryDTO);

        var response = categoryController.createCategory(categoryDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Electronics");
    }

    @Test
    void testCreateCategoryConflict() {
        when(categoryService.createCategory(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Already exists"));

        assertThatThrownBy(() -> categoryController.createCategory(categoryDTO))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetCategoryById() {
        when(categoryService.getCategoryById(1L)).thenReturn(categoryDTO);

        var response = categoryController.getCategoryById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Electronics");
    }

    @Test
    void testGetCategoryByIdNotFound() {
        when(categoryService.getCategoryById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        assertThatThrownBy(() -> categoryController.getCategoryById(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetAllCategories() {
        List<CategoryDTO> categories = new ArrayList<>();
        categories.add(categoryDTO);
        when(categoryService.getAllCategories()).thenReturn(categories);

        var response = categoryController.getAllCategories();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
    }

    @Test
    void testGetCategoriesByProductType() {
        List<CategoryDTO> categories = new ArrayList<>();
        categories.add(categoryDTO);
        when(categoryService.getCategoriesByProductType(ProductTypeName.PHYSICAL)).thenReturn(categories);

        var response = categoryController.getCategoriesByProductType(ProductTypeName.PHYSICAL);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
    }

    @Test
    void testGetActiveCategories() {
        List<CategoryDTO> categories = new ArrayList<>();
        categories.add(categoryDTO);
        when(categoryService.getActiveCategories()).thenReturn(categories);

        var response = categoryController.getActiveCategories();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
    }

    @Test
    void testUpdateCategory() {
        CategoryDTO updateDTO = new CategoryDTO();
        updateDTO.setId(1L);
        updateDTO.setName("Updated");
        updateDTO.setProductType(ProductTypeName.PHYSICAL);
        updateDTO.setIsActive(false);

        when(categoryService.updateCategory(1L, updateDTO)).thenReturn(updateDTO);

        var response = categoryController.updateCategory(1L, updateDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Updated");
    }

    @Test
    void testDeleteCategory() {
        var response = categoryController.deleteCategory(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void testDeleteCategoryNotFound() {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"))
                .when(categoryService).deleteCategory(999L);

        assertThatThrownBy(() -> categoryController.deleteCategory(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testActivateCategory() {
        var response = categoryController.activateCategory(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void testDeactivateCategory() {
        var response = categoryController.deactivateCategory(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}