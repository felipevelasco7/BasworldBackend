package com.basworld_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductAvailabilityDTO {
    private Long productId;
    private String productName;
    private String productStatus;

    private Long depotId;
    private String depotName;
    private String depotLocation;

    private Long stockQuantity;
    private Boolean available;
    private String status;
    private String offeringMode;
    private BigDecimal cost;
    private BigDecimal price;
}
