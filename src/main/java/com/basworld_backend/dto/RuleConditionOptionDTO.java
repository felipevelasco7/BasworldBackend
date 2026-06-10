package com.basworld_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RuleConditionOptionDTO {
    private Long id;
    private Long ruleConditionId;
    private String conditionDisplayName;
    private String value;
    private String displayName;
}