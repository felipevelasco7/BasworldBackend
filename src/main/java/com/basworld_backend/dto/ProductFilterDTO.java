package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductFilterDTO {
    private Long categoryId;
    private Long subcategoryId;
    private String categoryName;
    private String subcategoryName;

    private String name;

    private Long productTypeId;

    private Status status;

    private Long subcategoryId;
    private Long categoryId;

    private String depotName;

    private Boolean available;

}
