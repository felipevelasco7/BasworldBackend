package com.gymapp.basworld_backend.dto;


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

    @NotNull(message = "Active status is required")
    private Boolean active;

    // TODO: category and status enum
    //  private Category category;
    @NotBlank(message = "Product type is required")
    private String productType; // can be enum later

}
