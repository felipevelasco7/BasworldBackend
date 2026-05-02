package com.basworld_backend.dto;

import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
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

    private ProductType productType;

    private Status status;


}
