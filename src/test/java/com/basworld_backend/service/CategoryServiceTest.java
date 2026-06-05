package com.basworld_backend.service;

import com.basworld_backend.dto.CategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.entity.enums.Status;
import com.basworld_backend.mapper.CategoryMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.service.Impl.CategoryServiceImpl;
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
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private CategoryMapper categoryMapper;
    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category;
    private CategoryDTO categoryDTO;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Electronics");
        category.setProductType(ProductType.PHYSICAL);
        category.setStatus(Status.ACTIVE);
        category.setSubcategories(new ArrayList<>());

        categoryDTO = new CategoryDTO();
        categoryDTO.setId(1L);
        categoryDTO.setName("Electronics");
        categoryDTO.setProductType(ProductType.PHYSICAL);
        categoryDTO.setStatus(Status.ACTIVE);
    }


    @Test
    void testCreateCategoryDuplicate() {
        when(categoryRepository.findByNameAndProductType("Electronics", ProductType.PHYSICAL))
                .thenReturn(Optional.of(category));

        assertThatThrownBy(() -> categoryService.createCategory(categoryDTO))
                .isInstanceOf(ResponseStatusException.class);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void testGetCategoryById() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryMapper.toCategoryDTO(category)).thenReturn(categoryDTO);

        CategoryDTO result = categoryService.getCategoryById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Electronics");
    }

    @Test
    void testGetCategoryByIdNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetAllCategories() {
        List<Category> categories = Arrays.asList(category);
        when(categoryRepository.findAll()).thenReturn(categories);
        when(categoryMapper.toCategoryDTOList(categories)).thenReturn(Arrays.asList(categoryDTO));

        List<CategoryDTO> result = categoryService.getAllCategories();

        assertThat(result).hasSize(1);
        verify(categoryRepository).findAll();
    }


    @Test
    void testUpdateCategoryNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(999L, categoryDTO))
                .isInstanceOf(ResponseStatusException.class);
    }


    @Test
    void testDeleteCategoryNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.deleteCategory(999L))
                .isInstanceOf(ResponseStatusException.class);
    }
}