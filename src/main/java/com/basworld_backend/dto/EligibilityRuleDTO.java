package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.LogicalOperator;
import com.basworld_backend.entity.enums.OfferingMode;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotNull(message = "Product ID is required")
    @Schema(example = "1")
    private Long productId;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "Volvo FH 500")
    private String productName;

    @NotNull(message = "Depot ID is required")
    @Schema(example = "3")
    private Long depotId;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "Veghel Depot")
    private String depotName;

    @NotNull(message = "Logical operator is required")
    @Schema(description = "How selected condition groups are combined", example = "AND")
    private LogicalOperator logicalOperator = LogicalOperator.AND;

    // Always OR - options within the same condition group are always OR'd.
    // Not user-configurable; set by the server on every response.
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Options within the same condition group are always combined with OR", example = "OR")
    private LogicalOperator withinGroupLogicalOperator = LogicalOperator.OR;

    @NotNull(message = "Offering mode is required")
    @Schema(description = "Offering mode applied when this rule matches", example = "SALE")
    private OfferingMode offeringMode;

    @NotEmpty(message = "At least one condition option must be selected")
    @Schema(description = "IDs from /api/rule-conditions options", example = "[1, 4, 7]")
    private List<Long> selectedOptionIds;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Resolved selected condition options")
    private List<RuleConditionOptionDTO> selectedOptions;

    @Schema(example = "Available for Dutch depots when selected conditions match")
    private String description;

    @Schema(example = "true")
    private Boolean active = true;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
