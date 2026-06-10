package com.basworld_backend.controller;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.service.ProductRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Eligibility Rules")
@RestController
@RequestMapping("/api/eligibility-rules")
public class EligibilityRuleController {

    private final ProductRuleService productRuleService;

    public EligibilityRuleController(ProductRuleService productRuleService) {
        this.productRuleService = productRuleService;
    }

    @Operation(summary = "Create eligibility rule", description = "Used to create an eligibility rule")
    @PostMapping
    public ResponseEntity<EligibilityRuleDTO> createEligibilityRule(@Valid @RequestBody EligibilityRuleDTO ruleDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productRuleService.createEligibilityRule(ruleDTO));
    }

    @Operation(summary = "Fetch eligibility rules", description = "Optionally filter by productId and/or depotId")
    @GetMapping
    public ResponseEntity<List<EligibilityRuleDTO>> getAllEligibilityRules(
            @Parameter(description = "Filter by product ID", example = "1")
            @RequestParam(required = false) Long productId,
            @Parameter(description = "Filter by depot ID", example = "3")
            @RequestParam(required = false) Long depotId) {
        if (productId != null && depotId != null) {
            return ResponseEntity.ok(productRuleService.getEligibilityRulesByProductAndDepot(productId, depotId));
        } else if (productId != null) {
            return ResponseEntity.ok(productRuleService.getEligibilityRulesByProduct(productId));
        } else if (depotId != null) {
            return ResponseEntity.ok(productRuleService.getEligibilityRulesByDepot(depotId));
        }
        return ResponseEntity.ok(productRuleService.getAllEligibilityRules());
    }

    @Operation(summary = "Fetch a specific eligibility rule", description = "Used to grab a specific eligibility rule")
    @GetMapping("/{id}")
    public ResponseEntity<EligibilityRuleDTO> getEligibilityRuleById(@PathVariable Long id) {
        return ResponseEntity.ok(productRuleService.getEligibilityRuleById(id));
    }

    @Operation(summary = "Edit eligibility rule", description = "Used to change an eligibility rule")
    @PutMapping("/{id}")
    public ResponseEntity<EligibilityRuleDTO> updateEligibilityRule(
            @PathVariable Long id, @Valid @RequestBody EligibilityRuleDTO ruleDTO) {
        return ResponseEntity.ok(productRuleService.updateEligibilityRule(id, ruleDTO));
    }

    @Operation(summary = "Delete eligibility rule", description = "Used to delete an eligibility rule")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEligibilityRule(@PathVariable Long id) {
        productRuleService.deleteEligibilityRule(id);
        return ResponseEntity.noContent().build();
    }
}
