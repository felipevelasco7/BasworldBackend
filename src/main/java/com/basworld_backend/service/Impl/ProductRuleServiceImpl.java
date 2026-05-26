package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.entity.ProductRule;
import com.basworld_backend.entity.RuleCondition;
import com.basworld_backend.mapper.EligibilityRuleMapper;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.repository.ProductRuleRepository;
import com.basworld_backend.repository.RuleConditionRepository;
import com.basworld_backend.service.ProductRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductRuleServiceImpl implements ProductRuleService {

    private final ProductRuleRepository productRuleRepository;
    private final RuleConditionRepository ruleConditionRepository;
    private final ProductDepotRepository productDepotRepository;
    private final ProductRepository productRepository;
    private final DepotRepository depotRepository;
    private final EligibilityRuleMapper ruleMapper;

    public ProductRuleServiceImpl(
            ProductRuleRepository productRuleRepository,
            RuleConditionRepository ruleConditionRepository,
            ProductDepotRepository productDepotRepository,
            ProductRepository productRepository,
            DepotRepository depotRepository,
            EligibilityRuleMapper ruleMapper) {
        this.productRuleRepository = productRuleRepository;
        this.ruleConditionRepository = ruleConditionRepository;
        this.productDepotRepository = productDepotRepository;
        this.productRepository = productRepository;
        this.depotRepository = depotRepository;
        this.ruleMapper = ruleMapper;
    }

    @Override
    public EligibilityRuleDTO createEligibilityRule(EligibilityRuleDTO ruleDTO) {
        ProductDepot productDepot = verifyProductDepotExists(ruleDTO.getProductId(), ruleDTO.getDepotId());

        // Check if rule already exists for this product-depot combination
        if (productRuleRepository.findByProductDepotIdProductIdAndProductDepotIdDepotId(
                ruleDTO.getProductId(), ruleDTO.getDepotId()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Eligibility rule already exists for product " + ruleDTO.getProductId() +
                            " in depot " + ruleDTO.getDepotId()
            );
        }

        ProductRule rule = new ProductRule();
        rule.setProductDepot(productDepot);
        rule.setLogicalOperator(ruleDTO.getLogicalOperator());
        rule.setActive(ruleDTO.getActive() != null ? ruleDTO.getActive() : true);
        rule.setDescription(ruleDTO.getDescription());

        ProductRule savedRule = productRuleRepository.save(rule);

        // Create conditions - Hibernate will manage relationships
        if (ruleDTO.getConditions() != null && !ruleDTO.getConditions().isEmpty()) {
            List<RuleCondition> conditions = ruleDTO.getConditions().stream()
                    .map(conditionDTO -> {
                        RuleCondition condition = new RuleCondition();
                        condition.setRule(savedRule);
                        condition.setConditionType(conditionDTO.getConditionType());
                        condition.setValue(conditionDTO.getValue());
                        condition.setDescription(conditionDTO.getDescription());
                        return condition;
                    })
                    .collect(Collectors.toList());

            List<RuleCondition> savedConditions = ruleConditionRepository.saveAll(conditions);
            savedRule.setConditions(savedConditions);
        }

        return ruleMapper.toDTO(savedRule);
    }

    @Override
    public EligibilityRuleDTO getEligibilityRuleById(Long id) {
        ProductRule rule = verifyRuleExists(id);
        return ruleMapper.toDTO(rule);
    }

    @Override
    public List<EligibilityRuleDTO> getAllEligibilityRules() {
        return productRuleRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ruleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EligibilityRuleDTO> getEligibilityRulesByProductAndDepot(Long productId, Long depotId) {
        verifyProductDepotExists(productId, depotId);

        return productRuleRepository
                .findByProductDepotIdProductIdAndProductDepotIdDepotId(productId, depotId)
                .stream()
                .map(ruleMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all active eligibility rules for a specific product across all depots.
     *
     * DESIGN DECISION: We don't verify if the product exists.
     * Rationale (SRP - Single Responsibility):
     * - This method's responsibility is to return rules for a product
     * - Verifying product existence is the concern of ProductService
     * - Returning empty list for non-existent product is acceptable behavior
     *
     * This keeps the method focused and avoids tight coupling between services.
     */
    @Override
    public List<EligibilityRuleDTO> getEligibilityRulesByProduct(Long productId) {
        return productRuleRepository.findByProductDepotIdProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(ruleMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all active eligibility rules for a specific depot across all products.
     *
     * DESIGN DECISION: We don't verify if the depot exists.
     * Rationale (SRP - Single Responsibility):
     * - This method's responsibility is to return rules for a depot
     * - Verifying depot existence is the concern of DepotService
     * - Returning empty list for non-existent depot is acceptable behavior
     *
     * This keeps the method focused and avoids tight coupling between services.
     */
    @Override
    public List<EligibilityRuleDTO> getEligibilityRulesByDepot(Long depotId) {
        return productRuleRepository.findByProductDepotIdDepotIdOrderByCreatedAtDesc(depotId)
                .stream()
                .map(ruleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EligibilityRuleDTO updateEligibilityRule(Long id, EligibilityRuleDTO ruleDTO) {
        ProductRule rule = verifyRuleExists(id);

        // Verify product-depot exists
        ProductDepot productDepot = verifyProductDepotExists(ruleDTO.getProductId(), ruleDTO.getDepotId());
        rule.setProductDepot(productDepot);

        rule.setLogicalOperator(ruleDTO.getLogicalOperator());
        rule.setActive(ruleDTO.getActive() != null ? ruleDTO.getActive() : rule.getActive());
        rule.setDescription(ruleDTO.getDescription());

        // Update conditions
        /**
         * DESIGN DECISION: Using clear() + addAll() instead of deleteAll()
         *
         * Rationale (SRP - Single Responsibility):
         * - The ProductRule entity with @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
         *   has the responsibility to manage its conditions collection
         * - Hibernate's orphanRemoval mechanism automatically deletes orphaned conditions
         * - We should NOT manually delete conditions via RuleConditionRepository
         * - This violates SRP because the repository shouldn't have to know about deletion rules
         *
         * By using clear() + addAll() on the managed collection:
         * - Hibernate detects changes and automatically handles deletion
         * - No explicit repository call needed
         * - Single source of truth: the entity's cascade configuration
         */
        if (ruleDTO.getConditions() != null) {
            rule.getConditions().clear();

            List<RuleCondition> updatedConditions = ruleDTO.getConditions().stream()
                    .map(conditionDTO -> {
                        RuleCondition condition = new RuleCondition();
                        condition.setRule(rule);
                        condition.setConditionType(conditionDTO.getConditionType());
                        condition.setValue(conditionDTO.getValue());
                        condition.setDescription(conditionDTO.getDescription());
                        return condition;
                    })
                    .collect(Collectors.toList());

            rule.getConditions().addAll(updatedConditions);
        }

        ProductRule updatedRule = productRuleRepository.save(rule);
        return ruleMapper.toDTO(updatedRule);
    }

    @Override
    public void deleteEligibilityRule(Long id) {
        ProductRule rule = verifyRuleExists(id);
        productRuleRepository.delete(rule);
    }

    @Override
    public void activateEligibilityRule(Long id) {
        ProductRule rule = verifyRuleExists(id);
        rule.setActive(true);
        productRuleRepository.save(rule);
    }

    @Override
    public void deactivateEligibilityRule(Long id) {
        ProductRule rule = verifyRuleExists(id);
        rule.setActive(false);
        productRuleRepository.save(rule);
    }

    // Helper methods
    private ProductRule verifyRuleExists(Long id) {
        return productRuleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Eligibility rule not found with ID: " + id
                ));
    }

    private ProductDepot verifyProductDepotExists(Long productId, Long depotId) {
        return productDepotRepository.findById_ProductIdAndId_DepotId(productId, depotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product-Depot combination not found: Product ID " + productId + ", Depot ID " + depotId
                ));
    }
}