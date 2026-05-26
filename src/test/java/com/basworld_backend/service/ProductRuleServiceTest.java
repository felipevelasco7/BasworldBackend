package com.basworld_backend.service;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.dto.RuleConditionDTO;
import com.basworld_backend.entity.*;
import com.basworld_backend.entity.enums.ConditionType;
import com.basworld_backend.entity.enums.LogicalOperator;
import com.basworld_backend.mapper.EligibilityRuleMapper;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRuleRepository;
import com.basworld_backend.repository.RuleConditionRepository;
import com.basworld_backend.service.Impl.ProductRuleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRuleServiceTest {

    @Mock
    private ProductRuleRepository productRuleRepository;

    @Mock
    private RuleConditionRepository ruleConditionRepository;

    @Mock
    private ProductDepotRepository productDepotRepository;

    @Mock
    private EligibilityRuleMapper ruleMapper;

    @InjectMocks
    private ProductRuleServiceImpl productRuleService;

    private ProductRule rule;
    private ProductDepot productDepot;
    private EligibilityRuleDTO ruleDTO;
    private RuleConditionDTO conditionDTO;

    @BeforeEach
    void setUp() {
        // Setup ProductDepot
        productDepot = new ProductDepot();
        productDepot.setId(new ProductDepotId(1L, 1L));

        // Setup conditions
        RuleCondition condition = new RuleCondition();
        condition.setId(1L);
        condition.setConditionType(ConditionType.VEHICLE_TYPE);
        condition.setValue("TRUCK");
        condition.setDescription("Only trucks");

        // Setup ProductRule
        rule = new ProductRule();
        rule.setId(1L);
        rule.setProductDepot(productDepot);
        rule.setLogicalOperator(LogicalOperator.AND);
        rule.setActive(true);
        rule.setDescription("Test rule");
        rule.setConditions(new ArrayList<>(Arrays.asList(condition)));

        // Setup DTOs
        conditionDTO = new RuleConditionDTO();
        conditionDTO.setId(1L);
        conditionDTO.setConditionType(ConditionType.VEHICLE_TYPE);
        conditionDTO.setValue("TRUCK");
        conditionDTO.setDescription("Only trucks");

        ruleDTO = new EligibilityRuleDTO();
        ruleDTO.setId(1L);
        ruleDTO.setProductId(1L);
        ruleDTO.setDepotId(1L);
        ruleDTO.setLogicalOperator(LogicalOperator.AND);
        ruleDTO.setDescription("Test rule");
        ruleDTO.setActive(true);
        ruleDTO.setConditions(new ArrayList<>(Arrays.asList(conditionDTO)));
    }

    @Test
    void testCreateEligibilityRuleSuccess() {
        when(productDepotRepository.findById_ProductIdAndId_DepotId(1L, 1L))
                .thenReturn(Optional.of(productDepot));
        when(productRuleRepository.findByProductDepotIdProductIdAndProductDepotIdDepotId(1L, 1L))
                .thenReturn(Optional.empty());
        when(productRuleRepository.save(any())).thenReturn(rule);
        when(ruleConditionRepository.saveAll(any())).thenReturn(rule.getConditions());
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        EligibilityRuleDTO result = productRuleService.createEligibilityRule(ruleDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getLogicalOperator()).isEqualTo(LogicalOperator.AND);
        assertThat(result.getConditions()).hasSize(1);
        verify(productRuleRepository).save(any());
    }

    @Test
    void testCreateEligibilityRuleDuplicate() {
        when(productDepotRepository.findById_ProductIdAndId_DepotId(1L, 1L))
                .thenReturn(Optional.of(productDepot));
        when(productRuleRepository.findByProductDepotIdProductIdAndProductDepotIdDepotId(1L, 1L))
                .thenReturn(Optional.of(rule));

        assertThatThrownBy(() -> productRuleService.createEligibilityRule(ruleDTO))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("already exists");

        verify(productRuleRepository, never()).save(any());
    }

    @Test
    void testCreateEligibilityRuleProductDepotNotFound() {
        when(productDepotRepository.findById_ProductIdAndId_DepotId(999L, 999L))
                .thenReturn(Optional.empty());

        EligibilityRuleDTO invalidDTO = new EligibilityRuleDTO();
        invalidDTO.setProductId(999L);
        invalidDTO.setDepotId(999L);
        invalidDTO.setConditions(new ArrayList<>(Arrays.asList(conditionDTO)));

        assertThatThrownBy(() -> productRuleService.createEligibilityRule(invalidDTO))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void testGetEligibilityRuleByIdSuccess() {
        when(productRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        EligibilityRuleDTO result = productRuleService.getEligibilityRuleById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDescription()).isEqualTo("Test rule");
    }

    @Test
    void testGetEligibilityRuleByIdNotFound() {
        when(productRuleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productRuleService.getEligibilityRuleById(999L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void testGetAllEligibilityRules() {
        when(productRuleRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(Collections.singletonList(rule));
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        List<EligibilityRuleDTO> result = productRuleService.getAllEligibilityRules();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo(1L);
    }

    /**
     * Test getEligibilityRulesByProduct
     *
     * DESIGN DECISION: We don't verify product exists
     *
     * Rationale: Following SRP (Single Responsibility Principle)
     * - This service's responsibility is to manage eligibility rules
     * - Verifying product existence belongs to ProductService
     * - Returning an empty list for non-existent product is valid behavior
     * - This avoids tight coupling between services
     *
     * Therefore, we only need to stub the repository call that actually returns rules.
     */
    @Test
    void testGetEligibilityRulesByProduct() {
        // Only stub the method that's actually called
        when(productRuleRepository.findByProductDepotIdProductIdOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList(rule));
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        List<EligibilityRuleDTO> result = productRuleService.getEligibilityRulesByProduct(1L);

        assertThat(result).hasSize(1);
        verify(productRuleRepository).findByProductDepotIdProductIdOrderByCreatedAtDesc(1L);
    }

    /**
     * Test getEligibilityRulesByDepot
     *
     * DESIGN DECISION: We don't verify depot exists
     *
     * Rationale: Following SRP (Single Responsibility Principle)
     * - This service's responsibility is to manage eligibility rules
     * - Verifying depot existence belongs to DepotService
     * - Returning an empty list for non-existent depot is valid behavior
     * - This avoids tight coupling between services
     *
     * Therefore, we only need to stub the repository call that actually returns rules.
     */
    @Test
    void testGetEligibilityRulesByDepot() {
        // Only stub the method that's actually called
        when(productRuleRepository.findByProductDepotIdDepotIdOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList(rule));
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        List<EligibilityRuleDTO> result = productRuleService.getEligibilityRulesByDepot(1L);

        assertThat(result).hasSize(1);
        verify(productRuleRepository).findByProductDepotIdDepotIdOrderByCreatedAtDesc(1L);
    }

    /**
     * Test updateEligibilityRule
     *
     * DESIGN DECISION: Don't mock ruleConditionRepository.deleteAll()
     *
     * Rationale: Following SRP (Single Responsibility Principle) and DDD (Domain-Driven Design)
     * - The ProductRule entity is responsible for managing its conditions collection
     * - With @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true),
     *   Hibernate automatically deletes orphaned conditions when we clear the collection
     * - We should NOT manually call ruleConditionRepository.deleteAll()
     * - The repository's responsibility is CRUD operations, not understanding cascade rules
     * - When we call rule.getConditions().clear() + addAll(), Hibernate handles the rest
     *
     * This keeps separation of concerns clean and follows Hibernate best practices.
     */
    @Test
    void testUpdateEligibilityRuleSuccess() {
        when(productRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(productDepotRepository.findById_ProductIdAndId_DepotId(1L, 1L))
                .thenReturn(Optional.of(productDepot));
        when(productRuleRepository.save(any())).thenReturn(rule);
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        // Don't stub ruleConditionRepository - Hibernate handles orphan removal
        EligibilityRuleDTO result = productRuleService.updateEligibilityRule(1L, ruleDTO);

        assertThat(result.getId()).isEqualTo(1L);
        verify(productRuleRepository).save(any());
        // Don't verify deleteAll - Hibernate's orphanRemoval handles it
    }

    @Test
    void testUpdateEligibilityRuleNotFound() {
        when(productRuleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productRuleService.updateEligibilityRule(999L, ruleDTO))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void testDeleteEligibilityRuleSuccess() {
        when(productRuleRepository.findById(1L)).thenReturn(Optional.of(rule));

        productRuleService.deleteEligibilityRule(1L);

        verify(productRuleRepository).delete(rule);
    }

    @Test
    void testActivateEligibilityRuleSuccess() {
        rule.setActive(false);
        when(productRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(productRuleRepository.save(rule)).thenReturn(rule);

        productRuleService.activateEligibilityRule(1L);

        assertThat(rule.getActive()).isTrue();
        verify(productRuleRepository).save(rule);
    }

    @Test
    void testDeactivateEligibilityRuleSuccess() {
        when(productRuleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(productRuleRepository.save(rule)).thenReturn(rule);

        productRuleService.deactivateEligibilityRule(1L);

        assertThat(rule.getActive()).isFalse();
        verify(productRuleRepository).save(rule);
    }

    @Test
    void testCreateEligibilityRuleWithMultipleConditions() {
        RuleCondition condition1 = new RuleCondition();
        condition1.setId(1L);
        condition1.setConditionType(ConditionType.VEHICLE_TYPE);
        condition1.setValue("TRUCK");

        RuleCondition condition2 = new RuleCondition();
        condition2.setId(2L);
        condition2.setConditionType(ConditionType.BRAND);
        condition2.setValue("Volvo");

        rule.setConditions(new ArrayList<>(Arrays.asList(condition1, condition2)));

        RuleConditionDTO conditionDTO2 = new RuleConditionDTO();
        conditionDTO2.setConditionType(ConditionType.BRAND);
        conditionDTO2.setValue("Volvo");

        ruleDTO.setConditions(new ArrayList<>(Arrays.asList(conditionDTO, conditionDTO2)));

        when(productDepotRepository.findById_ProductIdAndId_DepotId(1L, 1L))
                .thenReturn(Optional.of(productDepot));
        when(productRuleRepository.findByProductDepotIdProductIdAndProductDepotIdDepotId(1L, 1L))
                .thenReturn(Optional.empty());
        when(productRuleRepository.save(any())).thenReturn(rule);
        when(ruleConditionRepository.saveAll(any())).thenReturn(rule.getConditions());
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        EligibilityRuleDTO result = productRuleService.createEligibilityRule(ruleDTO);

        assertThat(result.getConditions()).hasSize(2);
        assertThat(result.getConditions()).extracting("conditionType")
                .containsExactly(ConditionType.VEHICLE_TYPE, ConditionType.BRAND);
    }

    @Test
    void testGetEligibilityRulesByProductAndDepot() {
        when(productDepotRepository.findById_ProductIdAndId_DepotId(1L, 1L))
                .thenReturn(Optional.of(productDepot));
        when(productRuleRepository.findByProductDepotIdProductIdAndProductDepotIdDepotId(1L, 1L))
                .thenReturn(Optional.of(rule));
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        List<EligibilityRuleDTO> result = productRuleService.getEligibilityRulesByProductAndDepot(1L, 1L);

        assertThat(result).hasSize(1);
        verify(productRuleRepository).findByProductDepotIdProductIdAndProductDepotIdDepotId(1L, 1L);
    }
}