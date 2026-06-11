package com.basworld_backend.mapper;

import com.basworld_backend.dto.RuleConditionDTO;
import com.basworld_backend.dto.RuleConditionOptionDTO;
import com.basworld_backend.entity.RuleCondition;
import com.basworld_backend.entity.RuleConditionOption;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class RuleConditionMapper {

    public RuleConditionDTO toDTO(RuleCondition condition) {
        if (condition == null) return null;
        RuleConditionDTO dto = new RuleConditionDTO();
        dto.setId(condition.getId());
        dto.setDisplayName(condition.getDisplayName());
        if (condition.getOptions() != null) {
            dto.setOptions(condition.getOptions().stream()
                    .map(this::toOptionDTO)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    public RuleConditionOptionDTO toOptionDTO(RuleConditionOption option) {
        if (option == null) return null;
        RuleConditionOptionDTO dto = new RuleConditionOptionDTO();
        dto.setId(option.getId());
        dto.setValue(option.getValue());
        dto.setDisplayName(option.getDisplayName());
        if (option.getRuleCondition() != null) {
            dto.setRuleConditionId(option.getRuleCondition().getId());
            dto.setConditionDisplayName(option.getRuleCondition().getDisplayName());
        }
        return dto;
    }
}
