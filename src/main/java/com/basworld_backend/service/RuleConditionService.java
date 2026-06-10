package com.basworld_backend.service;

import com.basworld_backend.dto.RuleConditionDTO;

import java.util.List;

public interface RuleConditionService {
    List<RuleConditionDTO> getAllRuleConditions();
}