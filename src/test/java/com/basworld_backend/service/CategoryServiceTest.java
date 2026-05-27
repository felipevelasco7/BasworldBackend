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
    void testCreateCategorySuccess() {
        when(categoryRepository.findByNameAndProductType("Electronics", ProductType.PHYSICAL))
                .thenReturn(Optional.empty());
        when(categoryMapper.toCategory(categoryDTO)).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toCategoryDTO(category)).thenReturn(categoryDTO);

        CategoryDTO result = categoryService.createCategory(categoryDTO);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Electronics");
        verify(categoryRepository).save(category);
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
    void testGetCategoriesByProductType() {
        List<Category> categories = Arrays.asList(category);
        when(categoryRepository.findByProductType(ProductType.PHYSICAL)).thenReturn(categories);
        when(categoryMapper.toCategoryDTOList(categories)).thenReturn(Arrays.asList(categoryDTO));

        List<CategoryDTO> result = categoryService.getCategoriesByProductType(ProductType.PHYSICAL);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getProductType()).isEqualTo(ProductType.PHYSICAL);
    }

    @Test
    void testGetActiveCategories() {
        List<Category> categories = Arrays.asList(category);
        when(categoryRepository.findByActive(true)).thenReturn(categories);
        when(categoryMapper.toCategoryDTOList(categories)).thenReturn(Arrays.asList(categoryDTO));

        List<CategoryDTO> result = categoryService.getActiveCategories();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(Status.ACTIVE);
    }

    @Test
    void testUpdateCategorySuccess() {
        CategoryDTO updateDTO = new CategoryDTO();
        updateDTO.setName("Updated Electronics");
        updateDTO.setStatus(Status.ACTIVE);
        updateDTO.setProductType(ProductType.PHYSICAL);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.findByNameAndProductType("Updated Electronics", ProductType.PHYSICAL))
                .thenReturn(Optional.empty());
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toCategoryDTO(category)).thenReturn(categoryDTO);

        CategoryDTO result = categoryService.updateCategory(1L, updateDTO);

        assertThat(result).isNotNull();
        verify(categoryRepository).save(category);
    }

    @Test
    void testUpdateCategoryNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(999L, categoryDTO))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testDeleteCategory() {
        ProductRepository mockProductRepo = Mockito.mock(ProductRepository.class);
        when(mockProductRepo.findByCategoryId(1L)).thenReturn(new ArrayList<>());
        categoryService = new CategoryServiceImpl(categoryRepository, categoryMapper, mockProductRepo);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        categoryService.deleteCategory(1L);

        verify(categoryRepository).delete(category);
    }

    @Test
    void testDeleteCategoryNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.deleteCategory(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testActivateCategory() {
        category.setStatus(Status.ACTIVE);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        categoryService.activateCategory(1L);

        assertThat(category.getStatus()).isEqualTo(Status.ACTIVE);
        verify(categoryRepository).save(category);
    }

    @Test
    void testDeactivateCategory() {
        category.setStatus(Status.ARCHIVED);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        categoryService.deactivateCategory(1L);

        assertThat(category.getStatus()).isEqualTo(Status.ARCHIVED);
        verify(categoryRepository).save(category);
    }

    @Test
    void testCanCreateSameNameDifferentProductType() {
        when(categoryRepository.findByNameAndProductType("Electronics", ProductType.DOCUMENT))
                .thenReturn(Optional.empty());
        when(categoryMapper.toCategory(any())).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toCategoryDTO(category)).thenReturn(categoryDTO);

        CategoryDTO dto = new CategoryDTO();
        dto.setName("Electronics");
        dto.setProductType(ProductType.DOCUMENT);
        dto.setStatus(Status.ACTIVE);

        categoryService.createCategory(dto);

        verify(categoryRepository).save(category);
    }
}