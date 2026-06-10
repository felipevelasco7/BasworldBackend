package com.basworld_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RuleConditionDTO {
    @Schema(example = "1")
    private Long id;
    @Schema(example = "Vehicle type")
    private String displayName;
    @Schema(description = "Selectable options for this rule condition")
    private List<RuleConditionOptionDTO> options;
}
