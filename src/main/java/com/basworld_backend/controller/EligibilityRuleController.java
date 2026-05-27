package com.basworld_backend.controller;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.service.ProductRuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eligibility-rules")
public class EligibilityRuleController {

    private final ProductRuleService productRuleService;

    public EligibilityRuleController(ProductRuleService productRuleService) {
        this.productRuleService = productRuleService;
    }

    @PostMapping
    public ResponseEntity<EligibilityRuleDTO> createEligibilityRule(
            @Valid @RequestBody EligibilityRuleDTO ruleDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productRuleService.createEligibilityRule(ruleDTO));
    }

    @GetMapping
    public ResponseEntity<List<EligibilityRuleDTO>> getAllEligibilityRules() {
        return ResponseEntity.ok(productRuleService.getAllEligibilityRules());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EligibilityRuleDTO> getEligibilityRuleById(@PathVariable Long id) {
        return ResponseEntity.ok(productRuleService.getEligibilityRuleById(id));
    }

    @GetMapping("/by-product/{productId}")
    public ResponseEntity<List<EligibilityRuleDTO>> getEligibilityRulesByProduct(
            @PathVariable Long productId) {
        return ResponseEntity.ok(productRuleService.getEligibilityRulesByProduct(productId));
    }

    @GetMapping("/by-depot/{depotId}")
    public ResponseEntity<List<EligibilityRuleDTO>> getEligibilityRulesByDepot(
            @PathVariable Long depotId) {
        return ResponseEntity.ok(productRuleService.getEligibilityRulesByDepot(depotId));
    }

    @GetMapping("/by-product-depot/{productId}/{depotId}")
    public ResponseEntity<List<EligibilityRuleDTO>> getEligibilityRulesByProductAndDepot(
            @PathVariable Long productId,
            @PathVariable Long depotId) {
        return ResponseEntity.ok(productRuleService.getEligibilityRulesByProductAndDepot(productId, depotId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EligibilityRuleDTO> updateEligibilityRule(
            @PathVariable Long id,
            @Valid @RequestBody EligibilityRuleDTO ruleDTO) {
        return ResponseEntity.ok(productRuleService.updateEligibilityRule(id, ruleDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEligibilityRule(@PathVariable Long id) {
        productRuleService.deleteEligibilityRule(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activateEligibilityRule(@PathVariable Long id) {
        productRuleService.activateEligibilityRule(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateEligibilityRule(@PathVariable Long id) {
        productRuleService.deactivateEligibilityRule(id);
        return ResponseEntity.noContent().build();
    }
}