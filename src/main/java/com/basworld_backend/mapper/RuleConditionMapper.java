package com.basworld_backend.mapper;

import com.basworld_backend.dto.RuleConditionDTO;
import com.basworld_backend.entity.RuleCondition;
import org.springframework.stereotype.Component;

@Component
public class RuleConditionMapper {

    public RuleConditionDTO toDTO(RuleCondition condition) {
        if (condition == null) {
            return null;
        }

        RuleConditionDTO dto = new RuleConditionDTO();
        dto.setId(condition.getId());
        dto.setConditionType(condition.getConditionType());
        dto.setValue(condition.getValue());
        dto.setDescription(condition.getDescription());

        return dto;
    }

    public RuleCondition toEntity(RuleConditionDTO dto) {
        if (dto == null) {
            return null;
        }

        RuleCondition condition = new RuleCondition();
        condition.setId(dto.getId());
        condition.setConditionType(dto.getConditionType());
        condition.setValue(dto.getValue());
        condition.setDescription(dto.getDescription());

        return condition;
    }
}