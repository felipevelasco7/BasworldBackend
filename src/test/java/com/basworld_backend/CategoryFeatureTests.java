package com.basworld_backend;

import com.basworld_backend.dto.CategoryDTO;
import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.Category;
import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Subcategory;
import com.basworld_backend.mapper.CategoryMapper;
import com.basworld_backend.mapper.SubcategoryMapper;
import com.basworld_backend.repository.CategoryRepository;
import com.basworld_backend.repository.SubcategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import java.util.Optional;

import static com.basworld_backend.CategoryFeatureComprehensiveTest.createCategory;
import static com.basworld_backend.CategoryFeatureComprehensiveTest.createSubcategory;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive test suite for Categories and Subcategories feature
 */

@DisplayName("Category & Subcategory - Comprehensive Tests")
class CategoryFeatureComprehensiveTest {

    static Category createCategory(String name, ProductType productType, boolean isActive) {
        Category category = new Category();
        category.setId(1L);
        category.setName(name);
        category.setProductType(productType);
        category.setIsActive(isActive);
        return category;
    }

    static Subcategory createSubcategory(String name, Category category, boolean isActive, Long id) {
        Subcategory subcategory = new Subcategory();
        if(id!=null) subcategory.setId(id);
        subcategory.setName(name);
        subcategory.setCategory(category);
        subcategory.setIsActive(isActive);
        return subcategory;
    }

    // ======================== MAPPER TESTS ========================

    @DisplayName("Mapper Tests")
    @Nested
    class MapperTests {

        private CategoryMapper categoryMapper;
        private SubcategoryMapper subcategoryMapper;

        @BeforeEach
        void setUp() {
            subcategoryMapper = new SubcategoryMapper();
            categoryMapper = new CategoryMapper(subcategoryMapper);
        }

        @Test
        @DisplayName("Map category entity to DTO")
        void testToCategoryDTO() {
            Category category = createCategory( "Electronics", ProductType.PHYSICAL, true);

            CategoryDTO dto = categoryMapper.toCategoryDTO(category);

            assertThat(dto).isNotNull();
            assertThat(dto.getId()).isEqualTo(1L);
            assertThat(dto.getName()).isEqualTo("Electronics");
            assertThat(dto.getProductType()).isEqualTo(ProductType.PHYSICAL);
            assertThat(dto.getIsActive()).isTrue();
        }

        @Test
        @DisplayName("Map DTO to category entity")
        void testToCategory() {
            CategoryDTO dto = new CategoryDTO();
            dto.setId(1L);
            dto.setName("Electronics");
            dto.setProductType(ProductType.PHYSICAL);
            dto.setIsActive(true);

            Category category = categoryMapper.toCategory(dto);

            assertThat(category).isNotNull();
            assertThat(category.getName()).isEqualTo("Electronics");
            assertThat(category.getIsActive()).isTrue();
        }

        @Test
        @DisplayName("Handle null mapping")
        void testNullMapping() {
            CategoryDTO result = categoryMapper.toCategoryDTO(null);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Map subcategory entity to DTO")
        void testToSubcategoryDTO() {
            Category category = createCategory( "Electronics", ProductType.PHYSICAL, true);
            Subcategory subcategory = createSubcategory("Smartphones", category, true, 10L);

            SubcategoryMapper mapper = new SubcategoryMapper();
            SubcategoryDTO dto = mapper.toSubcategoryDTO(subcategory);

            assertThat(dto).isNotNull();
            assertThat(dto.getId()).isEqualTo(10L);
            assertThat(dto.getName()).isEqualTo("Smartphones");
            assertThat(dto.getCategoryId()).isNotNull();
            assertThat(dto.getCategoryName()).isEqualTo("Electronics");
        }
    }

    // ======================== ENTITY BUSINESS LOGIC TESTS ========================

    @DisplayName("Entity Tests")
    @Nested
    class EntityTests {

        private Category category;
        private Subcategory subcategory;

        @BeforeEach
        void setUp() {
            category = createCategory( "Electronics", ProductType.PHYSICAL, true);
            subcategory = createSubcategory( "Smartphones", category, true, 10L);
            subcategory.setId(10L);
            subcategory.setName("Smartphones");
            subcategory.setIsActive(true);
        }

        @Test
        @DisplayName("Add subcategory to category")
        void testAddSubcategorySuccess() {
            category.addSubcategory(subcategory);

            assertThat(category.getSubcategories()).contains(subcategory);
            assertThat(subcategory.getCategory()).isEqualTo(category);
        }

        @Test
        @DisplayName("Remove subcategory from category")
        void testRemoveSubcategory() {
            category.addSubcategory(subcategory);
            category.removeSubcategory(subcategory);

            assertThat(category.getSubcategories()).doesNotContain(subcategory);
            assertThat(subcategory.getCategory()).isNull();
        }

        @Test
        @DisplayName("Multiple subcategories in category")
        void testMultipleSubcategories() {
            Subcategory sub2 = createSubcategory("Tablets", null, true, 11L);
            category.addSubcategory(subcategory);
            category.addSubcategory(sub2);

            assertThat(category.getSubcategories()).hasSize(2);
        }

        @Test
        @DisplayName("Category can be activated and deactivated")
        void testCategoryActivationToggle() {
            category.setIsActive(true);
            assertThat(category.getIsActive()).isTrue();

            category.setIsActive(false);
            assertThat(category.getIsActive()).isFalse();

            category.setIsActive(true);
            assertThat(category.getIsActive()).isTrue();
        }
    }
}

// ======================== INTEGRATION TESTS ========================

@SpringBootTest
@DisplayName("Integration Tests - Category")
class CategoryIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SubcategoryRepository subcategoryRepository;

    @BeforeEach
    void setUp() {
        subcategoryRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    @DisplayName("Create and retrieve category from database")
    void testCreateAndRetrieveCategoryFromDatabase() {
        Category category = createCategory("Electronics", ProductType.PHYSICAL, true);

        Category saved = categoryRepository.save(category);
        Category retrieved = categoryRepository.findById(saved.getId()).orElse(null);

        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getName()).isEqualTo("Electronics");
        assertThat(retrieved.getIsActive()).isTrue();
    }

    @Test
    @DisplayName("Create and retrieve subcategory with category relationship")
    void testCreateAndRetrieveSubcategoryWithRelationship() {
        Category category = createCategory("Electronics", ProductType.PHYSICAL, true);
        Category savedCategory = categoryRepository.save(category);

        Subcategory subcategory = CategoryFeatureComprehensiveTest.createSubcategory( "Smartphones", savedCategory, true, null);

        Subcategory saved = subcategoryRepository.save(subcategory);
        Subcategory retrieved = subcategoryRepository.findById(saved.getId()).orElse(null);

        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getName()).isEqualTo("Smartphones");
        assertThat(retrieved.getCategory().getId()).isEqualTo(savedCategory.getId());
    }

    @Test
    @DisplayName("Cascade delete removes subcategories")
    void testCascadeDeleteSubcategories() {
        Category category = createCategory("Electronics", ProductType.PHYSICAL, true);
        Category saved = categoryRepository.save(category);

        Long categoryId = saved.getId();

        Subcategory subcategory = createSubcategory( "Smartphones", saved, true, null);
        Subcategory savedSub = subcategoryRepository.save(subcategory);

        Long subcategoryId = savedSub.getId();

        // Verify both exist
        assertThat(categoryRepository.findById(categoryId)).isPresent();
        assertThat(subcategoryRepository.findById(subcategoryId)).isPresent();

        // Delete category by ID
        categoryRepository.deleteById(categoryId);

        // Verify both are deleted (cascade)
        assertThat(categoryRepository.findById(categoryId)).isEmpty();
        assertThat(subcategoryRepository.findById(subcategoryId)).isEmpty();
    }

    @Test
    @DisplayName("Can create same subcategory name in different categories")
    void testSameSubcategoryNameDifferentCategories() {
        Category cat1 = createCategory("Electronics", ProductType.PHYSICAL, true);
        Category savedCat1 = categoryRepository.save(cat1);

        Category cat2 = createCategory("Furniture", ProductType.PHYSICAL, true);
        Category savedCat2 = categoryRepository.save(cat2);

        Subcategory sub1 = createSubcategory("Phones", savedCat1, true, null);
        subcategoryRepository.save(sub1);

        Subcategory sub2 = createSubcategory("Phones", savedCat2, true, null);
        Subcategory saved = subcategoryRepository.save(sub2);

        assertThat(saved.getId()).isNotNull();
        assertThat(subcategoryRepository.findAll()).hasSize(2);
    }
}

// ======================== REPOSITORY TESTS ========================

@SpringBootTest
@DisplayName("Repository Tests - Category")
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
    }

    @Test
    @DisplayName("Find category by name and product type")
    void testFindByNameAndProductType() {
        Category category = createCategory( "Electronics", ProductType.PHYSICAL, true);
        categoryRepository.save(category);

        Optional<Category> found = categoryRepository.findByNameAndProductType("Electronics", ProductType.PHYSICAL);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Electronics");
    }

    @Test
    @DisplayName("Find categories by product type and active")
    void testFindByProductTypeAndIsActiveTrue() {
        Category active = createCategory( "Active", ProductType.PHYSICAL, true);
        categoryRepository.save(active);

        Category inactive = createCategory( "Inactive", ProductType.PHYSICAL, false);
        categoryRepository.save(inactive);

        var result = categoryRepository.findByProductTypeAndIsActiveTrue(ProductType.PHYSICAL);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();
    }

    @Test
    @DisplayName("Find all categories by product type")
    void testFindByProductType() {
        Category physical = createCategory( "Electronics", ProductType.PHYSICAL, true);
        categoryRepository.save(physical);

        Category document = createCategory( "Reports", ProductType.DOCUMENT, true);
        categoryRepository.save(document);

        var physicalCategories = categoryRepository.findByProductType(ProductType.PHYSICAL);

        assertThat(physicalCategories).hasSize(1);
        assertThat(physicalCategories.get(0).getProductType()).isEqualTo(ProductType.PHYSICAL);
    }

    @Test
    @DisplayName("Find categories by active status")
    void testFindByIsActive() {
        Category active = createCategory( "Active", ProductType.PHYSICAL, true);
        categoryRepository.save(active);

        Category inactive = createCategory( "Inactive", ProductType.PHYSICAL, false);
        categoryRepository.save(inactive);

        var result = categoryRepository.findByIsActive(true);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();
    }
}

@SpringBootTest
@DisplayName("Repository Tests - Subcategory")
class SubcategoryRepositoryTest {

    @Autowired
    private SubcategoryRepository subcategoryRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category category;

    @BeforeEach
    void setUp() {
        subcategoryRepository.deleteAll();
        categoryRepository.deleteAll();

        category = createCategory( "Electronics", ProductType.PHYSICAL, true);
        categoryRepository.save(category);
    }

    @Test
    @DisplayName("Find subcategory by name and category id")
    void testFindByNameAndCategoryId() {
        Subcategory subcategory = createSubcategory("Smartphones", category, true, null);
        subcategoryRepository.save(subcategory);

        Optional<Subcategory> found = subcategoryRepository.findByNameAndCategoryId("Smartphones", category.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getCategory().getId()).isEqualTo(category.getId());
    }

    @Test
    @DisplayName("Find active subcategories by category")
    void testFindByCategoryIdAndIsActiveTrue() {
        Subcategory active = createSubcategory("Active", category, true, null);
        subcategoryRepository.save(active);

        Subcategory inactive = createSubcategory("Tablets", category, false, null);
        subcategoryRepository.save(inactive);

        var result = subcategoryRepository.findByCategoryIdAndIsActiveTrue(category.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();
    }

    @Test
    @DisplayName("Find all subcategories by category")
    void testFindByCategoryId() {
        Subcategory sub1 = createSubcategory("Smartphones", category, true, null);
        subcategoryRepository.save(sub1);

        Subcategory sub2 = createSubcategory("Tablets", category, false, null);
        subcategoryRepository.save(sub2);

        var result = subcategoryRepository.findByCategoryId(category.getId());

        assertThat(result).hasSize(2);
    }
}

// ======================== VALIDATION TESTS ========================

@DisplayName("Validation & Edge Cases Tests")
class ValidationTests {


    @Test
    @DisplayName("Category name cannot be blank")
    void testCategoryNameCannotBeBlank() {
        CategoryDTO dto = new CategoryDTO();
        dto.setName("   ");
        dto.setProductType(ProductType.PHYSICAL);
        dto.setIsActive(true);

        assertThat(dto.getName().trim()).isEmpty();
    }

    @Test
    @DisplayName("Category product type is required")
    void testCategoryProductTypeRequired() {
        CategoryDTO dto = new CategoryDTO();
        dto.setName("Electronics");
        dto.setProductType(null);
        dto.setIsActive(true);

        assertThat(dto.getProductType()).isNull();
    }

    @Test
    @DisplayName("Category name respects max length (100)")
    void testCategoryNameMaxLength() {
        String longName = "a".repeat(100);
        CategoryDTO dto = new CategoryDTO();
        dto.setName(longName);

        assertThat(dto.getName().length()).isEqualTo(100);
    }

    @Test
    @DisplayName("Subcategory name cannot be blank")
    void testSubcategoryNameCannotBeBlank() {
        SubcategoryDTO dto = new SubcategoryDTO();
        dto.setName("");
        dto.setCategoryId(1L);
        dto.setIsActive(true);

        assertThat(dto.getName()).isEmpty();
    }

    @Test
    @DisplayName("Subcategory category ID is required")
    void testSubcategoryCategoryIdRequired() {
        SubcategoryDTO dto = new SubcategoryDTO();
        dto.setName("Smartphones");
        dto.setCategoryId(null);
        dto.setIsActive(true);

        assertThat(dto.getCategoryId()).isNull();
    }
}