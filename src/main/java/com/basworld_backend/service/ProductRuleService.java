package com.basworld_backend.service;

import com.basworld_backend.dto.EligibilityRuleDTO;

import java.util.List;

public interface ProductRuleService {
    EligibilityRuleDTO createEligibilityRule(EligibilityRuleDTO ruleDTO);
    EligibilityRuleDTO getEligibilityRuleById(Long id);
    List<EligibilityRuleDTO> getAllEligibilityRules();
    List<EligibilityRuleDTO> getEligibilityRulesByProductAndDepot(Long productId, Long depotId);
    List<EligibilityRuleDTO> getEligibilityRulesByProduct(Long productId);
    List<EligibilityRuleDTO> getEligibilityRulesByDepot(Long depotId);
    EligibilityRuleDTO updateEligibilityRule(Long id, EligibilityRuleDTO ruleDTO);
    void deleteEligibilityRule(Long id);
    void activateEligibilityRule(Long id);
    void deactivateEligibilityRule(Long id);
}