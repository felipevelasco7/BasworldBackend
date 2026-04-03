package com.basworld_backend.dto;


import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
@Getter
@Setter
public class ProductDTO {
    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Product status is required, ACTIVE, ARCHIVED or DRAFT")
    private Status status;

    @NotNull(message = "Product type is required PHYSICAL,DOCUMENT or SERVICE")
    private ProductType productType;

    // TODO: category class
    @NotNull(message = "Product category is required")
    private String category;

}
