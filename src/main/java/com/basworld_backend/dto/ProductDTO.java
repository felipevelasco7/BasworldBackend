package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.Status;
import com.basworld_backend.entity.enums.ProductType;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank(message = "Product name is required")
    @Schema(example = "Volvo FH 500")
    private String name;

    @Schema(example = "Long-haul tractor unit")
    private String description;

    @Schema(example = "ACTIVE")
    private Status status;

    @Schema(description = "Product type used for filtering and category matching", example = "PHYSICAL")
    private ProductType productType;

    @NotNull(message = "Category ID is required")
    @Schema(example = "1")
    private Long categoryId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "Trucks")
    private String categoryName;

    @NotNull(message = "Subcategory ID is required")
    @Schema(example = "2")
    private Long subcategoryId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "Tractor units")
    private String subcategoryName;
}
