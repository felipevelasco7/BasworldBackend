package com.basworld_backend.controller;

import com.basworld_backend.dto.StatusUpdateDTO;
import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.enums.Status;
import com.basworld_backend.service.SubcategoryService;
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
class SubcategoryControllerTest {

    @Mock
    private SubcategoryService subcategoryService;

    private SubcategoryController subcategoryController;
    private SubcategoryDTO subcategoryDTO;

    @BeforeEach
    void setUp() {
        subcategoryController = new SubcategoryController(subcategoryService);

        subcategoryDTO = new SubcategoryDTO();
        subcategoryDTO.setId(10L);
        subcategoryDTO.setName("Smartphones");
        subcategoryDTO.setCategoryId(1L);
        subcategoryDTO.setCategoryName("Electronics");
        subcategoryDTO.setStatus(Status.ACTIVE);
    }

    @Test
    void testCreateSubcategory() {
        when(subcategoryService.createSubcategory(any())).thenReturn(subcategoryDTO);

        var response = subcategoryController.createSubcategory(1L, subcategoryDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Smartphones");
    }

    @Test
    void testCreateSubcategoryCategoryNotFound() {
        when(subcategoryService.createSubcategory(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));

        assertThatThrownBy(() -> subcategoryController.createSubcategory(1L, subcategoryDTO))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testCreateSubcategoryConflict() {
        when(subcategoryService.createSubcategory(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Already exists"));

        assertThatThrownBy(() -> subcategoryController.createSubcategory(1L, subcategoryDTO))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetSubcategoryById() {
        when(subcategoryService.getSubcategoryById(10L)).thenReturn(subcategoryDTO);

        var response = subcategoryController.getSubcategoryById(10L, 1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Smartphones");
    }

    @Test
    void testGetSubcategoryByIdNotFound() {
        when(subcategoryService.getSubcategoryById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        assertThatThrownBy(() -> subcategoryController.getSubcategoryById(999L, 1L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetSubcategoriesByCategoryId() {
        List<SubcategoryDTO> subcategories = new ArrayList<>();
        subcategories.add(subcategoryDTO);

        when(subcategoryService.getSubcategoriesByCategoryId(1L)).thenReturn(subcategories);

        var response = subcategoryController.getSubcategoriesByCategoryId(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
    }

    @Test
    void testGetActiveSubcategoriesByCategoryId() {
        // Arrange
        List<SubcategoryDTO> subcategories = new ArrayList<>();
        subcategories.add(subcategoryDTO);

        when(subcategoryService.getSubcategoriesByCategoryIdAndStatus(1L, Status.ACTIVE))
                .thenReturn(subcategories);

        // Act
        var response = subcategoryController.getActiveSubcategoriesByCategoryId(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);

        verify(subcategoryService).getSubcategoriesByCategoryIdAndStatus(1L, Status.ACTIVE);
    }

    @Test
    void testUpdateSubcategory() {
        SubcategoryDTO updateDTO = new SubcategoryDTO();
        updateDTO.setId(10L);
        updateDTO.setName("Updated");
        updateDTO.setCategoryId(1L);
        updateDTO.setCategoryName("Electronics");
        updateDTO.setStatus(Status.ARCHIVED);

        when(subcategoryService.updateSubcategory(10L, updateDTO)).thenReturn(updateDTO);

        var response = subcategoryController.updateSubcategory(10L, updateDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Updated");
    }

    @Test
    void testDeleteSubcategory() {
        var response = subcategoryController.deleteSubcategory(10L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void testDeleteSubcategoryNotFound() {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"))
                .when(subcategoryService).deleteSubcategory(999L);

        assertThatThrownBy(() -> subcategoryController.deleteSubcategory(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testUpdateSubcategoryStatus() {
        StatusUpdateDTO statusUpdateDTO = new StatusUpdateDTO();
        statusUpdateDTO.setStatus(Status.ACTIVE);

        var response = subcategoryController.updateSubcategoryStatus(10L, statusUpdateDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        verify(subcategoryService).updateSubcategoryStatus(10L, Status.ACTIVE);
    }


}