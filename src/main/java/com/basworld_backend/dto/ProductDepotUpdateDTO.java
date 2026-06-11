package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(example = "true")
    private Boolean available;

    @Min(0)
    @Schema(example = "12")
    private Long stockQuantity;

    @Schema(example = "ACTIVE")
    private Status status;

    @Schema(description = "How this product is offered from the depot", example = "SALE")
    private OfferingMode offeringMode; //needs to come from productRule

    @Min(0)
    @Schema(example = "95000.00")
    private BigDecimal cost;

    @Min(0)
    @Schema(example = "119000.00")
    private BigDecimal price;
}
