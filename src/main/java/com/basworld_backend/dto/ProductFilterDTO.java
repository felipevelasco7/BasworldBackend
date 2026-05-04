package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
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
    private ProductTypeName productType;

    private ProductStatus status;

    private String depotName;

    private Boolean available;

}
