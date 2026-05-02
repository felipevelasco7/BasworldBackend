package com.basworld_backend.dto;

import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.Status;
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

    private List<ProductType> productTypes;
    private List<Status> statuses;
    private List<String> categoryNames;
    private List<String> subcategoryNames;

}
