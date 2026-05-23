package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.entity.enums.Status;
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
    private Long id;

    @NotBlank(message = "Category name is required")
    private String name;

    @NotNull(message = "Product type is required (PHYSICAL, DOCUMENT, or SERVICE)")
    private ProductType productType;

    private Boolean isActive;

    private Status status;

    @Valid
    private List<SubcategoryDTO> subcategories;

}
