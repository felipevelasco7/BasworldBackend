package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.entity.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class CategoryDTO {
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank(message = "Category name is required")
    @Schema(example = "Trucks")
    private String name;

    @NotNull(message = "Product type is required (PHYSICAL, DOCUMENT, or SERVICE)")
    @Schema(description = "Type of products this category can contain", example = "PHYSICAL")
    private ProductType productType;

    @Schema(description = "Lifecycle status of the category", example = "ACTIVE")
    private Status status;

    @Valid
    @Schema(description = "Subcategories belonging to this category")
    private List<SubcategoryDTO> subcategories;

}
