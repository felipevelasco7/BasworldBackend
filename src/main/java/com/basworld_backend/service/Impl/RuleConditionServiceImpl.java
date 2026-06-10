package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.RuleConditionDTO;
import com.basworld_backend.mapper.RuleConditionMapper;
import com.basworld_backend.repository.RuleConditionRepository;
import com.basworld_backend.service.RuleConditionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RuleConditionServiceImpl implements RuleConditionService {

    private final RuleConditionRepository ruleConditionRepository;
    private final RuleConditionMapper ruleConditionMapper;

    public RuleConditionServiceImpl(RuleConditionRepository ruleConditionRepository, RuleConditionMapper ruleConditionMapper) {
        this.ruleConditionRepository = ruleConditionRepository;
        this.ruleConditionMapper = ruleConditionMapper;
    }

    @Override
    public List<RuleConditionDTO> getAllRuleConditions() {
        return ruleConditionRepository.findAll().stream()
                .map(ruleConditionMapper::toDTO)
                .collect(Collectors.toList());
    }
}