package com.basworld_backend.controller;

import com.basworld_backend.dto.RuleConditionDTO;
import com.basworld_backend.service.RuleConditionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Rule Conditions")
@RestController
@RequestMapping("/api/rule-conditions")
public class RuleConditionController {

    private final RuleConditionService ruleConditionService;

    public RuleConditionController(RuleConditionService ruleConditionService) {
        this.ruleConditionService = ruleConditionService;
    }

    @Operation(summary = "Fetch rule conditions", description = "Returns all seeded rule conditions with their available options")
    @GetMapping
    public ResponseEntity<List<RuleConditionDTO>> getAllRuleConditions() {
        return ResponseEntity.ok(ruleConditionService.getAllRuleConditions());
    }
}