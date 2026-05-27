package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.ConditionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RuleConditionDTO {

    private Long id;

    @NotNull(message = "Condition type is required")
    private ConditionType conditionType;

    @NotBlank(message = "Condition value is required")
    private String value;

    private String description;
}