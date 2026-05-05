package com.basworld_backend.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductAvailabilityDTO {
    //Going outwards, NO NEED FOR VALIDATION

    public Long productId ;
    public String productName;
    public String productStatus;

    public Long depotId;
    public String depotName;
    public String depotLocation;

    public Long stockQuantity;
    public Boolean available;
    public String offeringMode;
    public Long cost;
    public Long price;

}