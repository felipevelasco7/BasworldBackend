package com.basworld_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AvailabilityWebhookDTO {

    private String eventType; // CREATED, UPDATED, DELETED

    private Long productId;
    private String productName;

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
