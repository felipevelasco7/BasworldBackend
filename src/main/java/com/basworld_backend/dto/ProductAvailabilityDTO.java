package com.basworld_backend.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductAvailabilityDTO {
    //Going outwards, NO NEED FOR VALIDATION
    public Long id;
    public Long productId ;
    public String productName;
    public String productStatus;

    public Long depotId;
    public String depotName;
    public String depotLocation;

    public Long stockQuantity;
    public Boolean available;
    public String status;
    public String offeringMode; //will need to come from the service of productRule
    public BigDecimal cost;
    public BigDecimal price;

}