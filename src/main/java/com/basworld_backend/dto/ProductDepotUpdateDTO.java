package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.Status;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDepotUpdateDTO {

    private Boolean available;

    @Min(0)
    private Long stockQuantity;

    private Status status;

    private OfferingMode offeringMode; //needs to come from productRule

    @Min(0)
    private BigDecimal cost;

    @Min(0)
    private BigDecimal price;
}
