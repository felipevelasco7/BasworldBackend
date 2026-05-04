package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private Long id;

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    private ProductStatus status;

    @NotNull(message = "Product type is required")
    private ProductTypeName productType;

    @NotNull(message = "Category is required")
    private Long categoryId;

    private Long subcategoryId;
}
