package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.LogicalOperator;
import com.basworld_backend.entity.enums.OfferingMode;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityRuleDTO {

    private Long id;

    @NotNull(message = "Product ID is required")
    private Long productId;
    private String productName;

    @NotNull(message = "Depot ID is required")
    private Long depotId;
    private String depotName;

    @NotNull(message = "Logical operator is required")
    private LogicalOperator logicalOperator = LogicalOperator.AND;

    // Always OR — options within the same condition group are always OR'd.
    // Not user-configurable; set by the server on every response.
    private LogicalOperator withinGroupLogicalOperator = LogicalOperator.OR;

    @NotNull(message = "Offering mode is required")
    private OfferingMode offeringMode;

    @NotEmpty(message = "At least one condition option must be selected")
    private List<Long> selectedOptionIds;

    private List<RuleConditionOptionDTO> selectedOptions;

    private String description;

    private Boolean active = true;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
