package com.basworld_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RuleConditionOptionDTO {
    @Schema(example = "1")
    private Long id;
    @Schema(example = "1")
    private Long ruleConditionId;
    @Schema(example = "Vehicle type")
    private String conditionDisplayName;
    @Schema(example = "TRUCK")
    private String value;
    @Schema(example = "Truck")
    private String displayName;
}
