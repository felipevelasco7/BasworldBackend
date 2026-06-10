package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(example = "1")
    private Long productId;

    @NotNull
    @Schema(example = "3")
    private Long depotId;

    @NotNull
    @Schema(example = "12")
    private Long stockQuantity;

    @NotNull
    @Schema(example = "723.00")
    private BigDecimal cost;

    @NotNull
    @Schema(example = "113.00")
    private BigDecimal price;

    @NotNull
    @Schema(example = "true")
    private Boolean available;

    @Schema(example = "ACTIVE")
    private Status status;
}
