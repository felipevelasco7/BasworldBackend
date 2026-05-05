package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductFilterOptionsDTO {

    private List<ProductTypeName> productTypes;
    private List<ProductStatus> statuses;
    private List<String> categoryNames;
    private List<String> subcategoryNames;
}
