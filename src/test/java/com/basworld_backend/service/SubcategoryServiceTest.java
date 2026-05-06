package com.basworld_backend.service;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.entity.Subcategory;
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
        category.setActive(true);
        category.setSubcategories(new ArrayList<>());

        subcategory = new Subcategory();
        subcategory.setId(10L);
        subcategory.setName("Smartphones");
        subcategory.setCategory(category);
        subcategory.setActive(true);

        subcategoryDTO = new SubcategoryDTO();
        subcategoryDTO.setId(10L);
        subcategoryDTO.setName("Smartphones");
        subcategoryDTO.setCategoryId(1L);
        subcategoryDTO.setCategoryName("Electronics");
        subcategoryDTO.setIsActive(true);
    }

    @Test
    void testCreateSubcategorySuccess() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(subcategoryRepository.findByNameAndCategoryId("Smartphones", 1L)).thenReturn(Optional.empty());
        when(subcategoryMapper.toSubcategory(subcategoryDTO)).thenReturn(subcategory);
        when(subcategoryRepository.save(subcategory)).thenReturn(subcategory);
        when(subcategoryMapper.toSubcategoryDTO(subcategory)).thenReturn(subcategoryDTO);

        SubcategoryDTO result = subcategoryService.createSubcategory(subcategoryDTO);

        assertThat(result.getName()).isEqualTo("Smartphones");
        verify(subcategoryRepository).save(subcategory);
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
    void testGetSubcategoriesByCategoryId() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(subcategoryRepository.findByCategoryId(1L)).thenReturn(Arrays.asList(subcategory));
        when(subcategoryMapper.toSubcategoryDTOList(Arrays.asList(subcategory)))
                .thenReturn(Arrays.asList(subcategoryDTO));

        List<SubcategoryDTO> result = subcategoryService.getSubcategoriesByCategoryId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategoryId()).isEqualTo(1L);
    }

    @Test
    void testGetSubcategoriesByCategoryIdNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subcategoryService.getSubcategoriesByCategoryId(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetActiveSubcategoriesByCategoryId() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(subcategoryRepository.findByCategoryIdAndActiveTrue(1L))
                .thenReturn(Arrays.asList(subcategory));
        when(subcategoryMapper.toSubcategoryDTOList(Arrays.asList(subcategory)))
                .thenReturn(Arrays.asList(subcategoryDTO));

        List<SubcategoryDTO> result = subcategoryService.getActiveSubcategoriesByCategoryId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();
    }


    @Test
    void testUpdateSubcategorySuccess() {
        SubcategoryDTO updateDTO = new SubcategoryDTO();
        updateDTO.setName("Updated Smartphones");
        updateDTO.setIsActive(false);
        updateDTO.setCategoryId(1L);

        Subcategory existingSubcategory = new Subcategory();
        existingSubcategory.setId(10L);
        existingSubcategory.setName("Smartphones");
        existingSubcategory.setActive(true);
        existingSubcategory.setCategory(category);

        SubcategoryDTO expectedDTO = new SubcategoryDTO();
        expectedDTO.setId(10L);
        expectedDTO.setName("Updated Smartphones");
        expectedDTO.setIsActive(false);
        expectedDTO.setCategoryId(1L);

        when(subcategoryRepository.findById(10L)).thenReturn(Optional.of(existingSubcategory));
        when(subcategoryRepository.findByNameAndCategoryId("Updated Smartphones", 1L))
                .thenReturn(Optional.empty());
        when(subcategoryRepository.save(existingSubcategory)).thenReturn(existingSubcategory);
        when(subcategoryMapper.toSubcategoryDTO(existingSubcategory)).thenReturn(expectedDTO);

        SubcategoryDTO result = subcategoryService.updateSubcategory(10L, updateDTO);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Smartphones");
        assertThat(result.getIsActive()).isFalse();
        assertThat(result.getCategoryId()).isEqualTo(1L);
        verify(subcategoryRepository).findById(10L);
        verify(subcategoryRepository).findByNameAndCategoryId("Updated Smartphones", 1L);
        verify(subcategoryRepository).save(existingSubcategory);
    }

    @Test
    void testUpdateSubcategoryNotFound() {
        when(subcategoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subcategoryService.updateSubcategory(999L, subcategoryDTO))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testDeleteSubcategory() {
        ProductRepository mockProductRepo = Mockito.mock(ProductRepository.class);
        when(mockProductRepo.findBySubcategoryId(10L)).thenReturn(new ArrayList<>());
        subcategoryService = new SubcategoryServiceImpl(subcategoryRepository, categoryRepository, subcategoryMapper, mockProductRepo);

        when(subcategoryRepository.findById(10L)).thenReturn(Optional.of(subcategory));

        subcategoryService.deleteSubcategory(10L);

        verify(subcategoryRepository).delete(subcategory);
    }

    @Test
    void testDeleteSubcategoryNotFound() {
        when(subcategoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subcategoryService.deleteSubcategory(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testActivateSubcategory() {
        subcategory.setActive(false);
        when(subcategoryRepository.findById(10L)).thenReturn(Optional.of(subcategory));

        subcategoryService.activateSubcategory(10L);

        assertThat(subcategory.getActive()).isTrue();
        verify(subcategoryRepository).save(subcategory);
    }

    @Test
    void testDeactivateSubcategory() {
        subcategory.setActive(true);
        when(subcategoryRepository.findById(10L)).thenReturn(Optional.of(subcategory));

        subcategoryService.deactivateSubcategory(10L);

        assertThat(subcategory.getActive()).isFalse();
        verify(subcategoryRepository).save(subcategory);
    }

    @Test
    void testSameNameDifferentCategories() {
        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("Furniture");

        Subcategory sub2 = new Subcategory();
        sub2.setName("Smartphones");
        sub2.setCategory(category2);

        SubcategoryDTO dto2 = new SubcategoryDTO();
        dto2.setName("Smartphones");
        dto2.setCategoryId(2L);
        dto2.setIsActive(true);

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category2));
        when(subcategoryRepository.findByNameAndCategoryId("Smartphones", 2L))
                .thenReturn(Optional.empty());
        when(subcategoryMapper.toSubcategory(dto2)).thenReturn(sub2);
        when(subcategoryRepository.save(sub2)).thenReturn(sub2);
        when(subcategoryMapper.toSubcategoryDTO(sub2)).thenReturn(dto2);

        subcategoryService.createSubcategory(dto2);

        verify(subcategoryRepository).save(sub2);
    }
}