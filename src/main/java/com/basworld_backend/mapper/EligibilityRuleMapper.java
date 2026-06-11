package com.basworld_backend.mapper;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.entity.ProductRule;
import com.basworld_backend.entity.enums.LogicalOperator;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class EligibilityRuleMapper {

    private final RuleConditionMapper conditionMapper;

    public EligibilityRuleMapper(RuleConditionMapper conditionMapper) {
        this.conditionMapper = conditionMapper;
    }

    public EligibilityRuleDTO toDTO(ProductRule rule) {
        if (rule == null) return null;

        EligibilityRuleDTO dto = new EligibilityRuleDTO();
        dto.setId(rule.getId());

        if (rule.getProductDepot() != null) {
            if (rule.getProductDepot().getProduct() != null) {
                dto.setProductId(rule.getProductDepot().getProduct().getId());
                dto.setProductName(rule.getProductDepot().getProduct().getName());
            }
            if (rule.getProductDepot().getDepot() != null) {
                dto.setDepotId(rule.getProductDepot().getDepot().getId());
                dto.setDepotName(rule.getProductDepot().getDepot().getName());
            }
        }

        dto.setLogicalOperator(rule.getLogicalOperator());
        dto.setWithinGroupLogicalOperator(LogicalOperator.OR);
        dto.setActive(rule.getActive());
        dto.setDescription(rule.getDescription());
        dto.setOfferingMode(rule.getOfferingMode());
        dto.setCreatedAt(rule.getCreatedAt());
        dto.setUpdatedAt(rule.getUpdatedAt());

        if (rule.getSelectedOptions() != null) {
            dto.setSelectedOptions(rule.getSelectedOptions().stream()
                    .map(conditionMapper::toOptionDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}
