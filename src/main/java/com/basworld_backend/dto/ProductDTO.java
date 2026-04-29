package com.basworld_backend.dto;


import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    private Status status;

    @NotNull(message = "Product type is required PHYSICAL,DOCUMENT or SERVICE")
    private ProductType productType;

    @NotNull(message = "Category ID is required")
    private Long categoryId;
    private String categoryName;

    @NotNull(message = "Subcategory ID is required")
    private Long subcategoryId;
    private String subcategoryName;

}
