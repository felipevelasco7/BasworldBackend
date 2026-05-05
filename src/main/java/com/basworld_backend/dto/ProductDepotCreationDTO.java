package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.OfferingMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductDepotCreationDTO {

    @NotNull
    private Long productId;
    @NotNull
    private Long depotId;
    @NotNull
    private Long stockQuantity;
    @NotNull
    private BigDecimal cost;
    @NotNull
    private BigDecimal price;
    @NotNull
    private Boolean available;
    @NotNull
    private OfferingMode offeringMode;
}
