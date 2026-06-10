package com.basworld_backend.dto;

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
    private Long id;
    private String displayName;
    private List<RuleConditionOptionDTO> options;
}
