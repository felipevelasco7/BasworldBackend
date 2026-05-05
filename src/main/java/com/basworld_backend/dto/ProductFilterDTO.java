package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductFilterDTO {
    //this is for when someone is trying to filter a list

    private String name;

    private ProductType productType;

    private ProductStatus status;

    private Long categoryId;

    private String categoryName;

    private String subcategoryName;

    private Long subcategoryId;

    private String depotName;

    private Boolean available;

    private OfferingMode offeringMode;
}
