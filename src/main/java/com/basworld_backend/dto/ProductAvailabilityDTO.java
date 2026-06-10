package com.basworld_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(example = "1")
    private Long productId;
    @Schema(example = "Volvo FH 500")
    private String productName;
    @Schema(example = "ACTIVE")
    private String productStatus;

    @Schema(example = "3")
    private Long depotId;
    @Schema(example = "Veghel Depot")
    private String depotName;
    @Schema(example = "Veghel, Netherlands")
    private String depotLocation;

    @Schema(example = "12")
    private Long stockQuantity;
    @Schema(example = "true")
    private Boolean available;
    @Schema(example = "ACTIVE")
    private String status;
    @Schema(example = "SALE")
    private String offeringMode;
    @Schema(example = "95000.00")
    private BigDecimal cost;
    @Schema(example = "119000.00")
    private BigDecimal price;
}
