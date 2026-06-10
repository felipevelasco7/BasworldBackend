package com.basworld_backend.controller;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.service.ProductRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name="Eligibility Rules")
@RestController
@RequestMapping("/api/eligibility-rules")
public class EligibilityRuleController {

    private final ProductRuleService productRuleService;

    public EligibilityRuleController(ProductRuleService productRuleService) {
        this.productRuleService = productRuleService;
    }

    @Operation(summary = "Create eligibility rule", description = "Used to create an eligibility rule")
    @PostMapping
    public ResponseEntity<EligibilityRuleDTO> createEligibilityRule(
            @Valid @RequestBody EligibilityRuleDTO ruleDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productRuleService.createEligibilityRule(ruleDTO));
    }

    @Operation(summary = "Fetch eligibility rules", description = "Used to grab a list of existing eligibility rules")
    @GetMapping
    public ResponseEntity<List<EligibilityRuleDTO>> getAllEligibilityRules() {
        return ResponseEntity.ok(productRuleService.getAllEligibilityRules());
    }

    @Operation(summary = "Fetch a specific eligibility rule", description = "Used to grab a specific eligibility rule")
    @GetMapping("/{id}")
    public ResponseEntity<EligibilityRuleDTO> getEligibilityRuleById(@PathVariable Long id) {
        return ResponseEntity.ok(productRuleService.getEligibilityRuleById(id));
    }

    @Operation(summary = "Fetch eligibility rules by product", description = "Used to grab eligibility rules for a product")
    @GetMapping("/by-product/{productId}")
    public ResponseEntity<List<EligibilityRuleDTO>> getEligibilityRulesByProduct(
            @PathVariable Long productId) {
        return ResponseEntity.ok(productRuleService.getEligibilityRulesByProduct(productId));
    }

    @Operation(summary = "Fetch eligibility rules by depot", description = "Used to grab eligibility rules for a depot")
    @GetMapping("/by-depot/{depotId}")
    public ResponseEntity<List<EligibilityRuleDTO>> getEligibilityRulesByDepot(
            @PathVariable Long depotId) {
        return ResponseEntity.ok(productRuleService.getEligibilityRulesByDepot(depotId));
    }

    @Operation(summary = "Fetch eligibility rules by product and depot", description = "Used to grab eligibility rules for a product and depot")
    @GetMapping("/by-product-depot/{productId}/{depotId}")
    public ResponseEntity<List<EligibilityRuleDTO>> getEligibilityRulesByProductAndDepot(
            @PathVariable Long productId,
            @PathVariable Long depotId) {
        return ResponseEntity.ok(productRuleService.getEligibilityRulesByProductAndDepot(productId, depotId));
    }

    @Operation(summary = "Edit eligibility rule", description = "Used to change an eligibility rule")
    @PutMapping("/{id}")
    public ResponseEntity<EligibilityRuleDTO> updateEligibilityRule(
            @PathVariable Long id,
            @Valid @RequestBody EligibilityRuleDTO ruleDTO) {
        return ResponseEntity.ok(productRuleService.updateEligibilityRule(id, ruleDTO));
    }

    @Operation(summary = "Delete eligibility rule", description = "Used to delete an eligibility rule")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEligibilityRule(@PathVariable Long id) {
        productRuleService.deleteEligibilityRule(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate eligibility rule", description = "Used to activate an eligibility rule")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activateEligibilityRule(@PathVariable Long id) {
        productRuleService.activateEligibilityRule(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Deactivate eligibility rule", description = "Used to deactivate an eligibility rule")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateEligibilityRule(@PathVariable Long id) {
        productRuleService.deactivateEligibilityRule(id);
        return ResponseEntity.noContent().build();
    }
}
