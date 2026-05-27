package com.basworld_backend.mapper;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.dto.RuleConditionDTO;
import com.basworld_backend.entity.ProductRule;
import com.basworld_backend.entity.RuleCondition;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EligibilityRuleMapper {

    private final RuleConditionMapper conditionMapper;

    public EligibilityRuleMapper(RuleConditionMapper conditionMapper) {
        this.conditionMapper = conditionMapper;
    }

    public EligibilityRuleDTO toDTO(ProductRule rule) {
        if (rule == null) {
            return null;
        }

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
        dto.setActive(rule.getActive());
        dto.setDescription(rule.getDescription());
        dto.setCreatedAt(rule.getCreatedAt());
        dto.setUpdatedAt(rule.getUpdatedAt());

        if (rule.getConditions() != null) {
            List<RuleConditionDTO> conditionDTOs = rule.getConditions().stream()
                    .map(conditionMapper::toDTO)
                    .collect(Collectors.toList());
            dto.setConditions(conditionDTOs);
        }

        return dto;
    }

    public ProductRule toEntity(EligibilityRuleDTO dto) {
        if (dto == null) {
            return null;
        }

        ProductRule rule = new ProductRule();
        rule.setId(dto.getId());
        rule.setLogicalOperator(dto.getLogicalOperator());
        rule.setActive(dto.getActive());
        rule.setDescription(dto.getDescription());

        if (dto.getConditions() != null) {
            List<RuleCondition> conditions = dto.getConditions().stream()
                    .map(conditionMapper::toEntity)
                    .collect(Collectors.toList());
            rule.setConditions(conditions);
            // Set the rule reference for each condition
            conditions.forEach(c -> c.setRule(rule));
        }

        return rule;
    }
}