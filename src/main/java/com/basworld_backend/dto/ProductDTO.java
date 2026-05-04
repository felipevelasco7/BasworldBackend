package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductType;
import jakarta.validation.constraints.NotBlank;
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

    private ProductType productType;

    private Long categoryId;

    private Long subcategoryId;
}
