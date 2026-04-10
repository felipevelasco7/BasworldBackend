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

    private String name;

    private ProductType productType;

    private Status status;

    //will be a category type later
    private String category;

}
