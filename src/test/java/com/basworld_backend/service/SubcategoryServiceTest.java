package com.basworld_backend.service;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.entity.Subcategory;
import com.basworld_backend.entity.enums.Status;
import com.basworld_backend.mapper.SubcategoryMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.SubcategoryRepository;
import com.basworld_backend.service.Impl.CategoryServiceImpl;
import com.basworld_backend.service.Impl.SubcategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubcategoryServiceTest {

    @Mock
    private SubcategoryRepository subcategoryRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private SubcategoryMapper subcategoryMapper;
    @InjectMocks
    private SubcategoryServiceImpl subcategoryService;

    private Category category;
    private Subcategory subcategory;
    private SubcategoryDTO subcategoryDTO;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Electronics");
        category.setProductType(ProductType.PHYSICAL);
        category.setStatus(Status.ACTIVE);
        category.setSubcategories(new ArrayList<>());

        subcategory = new Subcategory();
        subcategory.setId(10L);
        subcategory.setName("Smartphones");
        subcategory.setCategory(category);
        subcategory.setStatus(Status.ACTIVE);

        subcategoryDTO = new SubcategoryDTO();
        subcategoryDTO.setId(10L);
        subcategoryDTO.setName("Smartphones");
        subcategoryDTO.setCategoryId(1L);
        subcategoryDTO.setCategoryName("Electronics");
        subcategoryDTO.setStatus(Status.ACTIVE);
    }

    @Test
    void testCreateSubcategoryCategoryNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        SubcategoryDTO dto = new SubcategoryDTO();
        dto.setCategoryId(999L);
        dto.setName("Smartphones");

        assertThatThrownBy(() -> subcategoryService.createSubcategory(dto))
                .isInstanceOf(ResponseStatusException.class);
        verify(subcategoryRepository, never()).save(any());
    }

    @Test
    void testCreateSubcategoryDuplicate() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(subcategoryRepository.findByNameAndCategoryId("Smartphones", 1L))
                .thenReturn(Optional.of(subcategory));

        assertThatThrownBy(() -> subcategoryService.createSubcategory(subcategoryDTO))
                .isInstanceOf(ResponseStatusException.class);
        verify(subcategoryRepository, never()).save(any());
    }

    @Test
    void testGetSubcategoryById() {
        when(subcategoryRepository.findById(10L)).thenReturn(Optional.of(subcategory));
        when(subcategoryMapper.toSubcategoryDTO(subcategory)).thenReturn(subcategoryDTO);

        SubcategoryDTO result = subcategoryService.getSubcategoryById(10L);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getName()).isEqualTo("Smartphones");
    }

    @Test
    void testGetSubcategoryByIdNotFound() {
        when(subcategoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subcategoryService.getSubcategoryById(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetAllSubcategories() {
        when(subcategoryRepository.findAll()).thenReturn(Arrays.asList(subcategory));
        when(subcategoryMapper.toSubcategoryDTOList(Arrays.asList(subcategory)))
                .thenReturn(Arrays.asList(subcategoryDTO));

        List<SubcategoryDTO> result = subcategoryService.getAllSubcategories();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Smartphones");
    }


    @Test
    void testUpdateSubcategoryNotFound() {
        when(subcategoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subcategoryService.updateSubcategory(999L, subcategoryDTO))
                .isInstanceOf(ResponseStatusException.class);
    }


    @Test
    void testDeleteSubcategoryNotFound() {
        when(subcategoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subcategoryService.deleteSubcategory(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

}