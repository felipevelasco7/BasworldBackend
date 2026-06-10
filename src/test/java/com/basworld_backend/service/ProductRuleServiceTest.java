package com.basworld_backend.service;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.dto.RuleConditionOptionDTO;
import com.basworld_backend.entity.*;
import com.basworld_backend.entity.enums.LogicalOperator;
import com.basworld_backend.mapper.EligibilityRuleMapper;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRuleRepository;
import com.basworld_backend.repository.RuleConditionOptionRepository;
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
    private RuleConditionOptionRepository ruleConditionOptionRepository;

    @Mock
    private ProductDepotRepository productDepotRepository;

    @Mock
    private EligibilityRuleMapper ruleMapper;

    @InjectMocks
    private ProductRuleServiceImpl productRuleService;

    private ProductRule rule;
    private ProductDepot productDepot;
    private EligibilityRuleDTO ruleDTO;
    private RuleConditionOptionDTO optionDTO;

    @BeforeEach
    void setUp() {
        productDepot = new ProductDepot();
        productDepot.setId(new ProductDepotId(1L, 1L));

        RuleCondition condition = new RuleCondition();
        condition.setId(1L);
        condition.setDisplayName("Vehicle Type");

        RuleConditionOption option = new RuleConditionOption();
        option.setId(1L);
        option.setRuleCondition(condition);
        option.setValue("truck");
        option.setDisplayName("Truck");

        rule = new ProductRule();
        rule.setId(1L);
        rule.setProductDepot(productDepot);
        rule.setLogicalOperator(LogicalOperator.AND);
        rule.setActive(true);
        rule.setDescription("Test rule");
        rule.setSelectedOptions(new ArrayList<>(List.of(option)));

        optionDTO = new RuleConditionOptionDTO();
        optionDTO.setId(1L);
        optionDTO.setRuleConditionId(1L);
        optionDTO.setConditionDisplayName("Vehicle Type");
        optionDTO.setValue("truck");
        optionDTO.setDisplayName("Truck");

        ruleDTO = new EligibilityRuleDTO();
        ruleDTO.setId(1L);
        ruleDTO.setProductId(1L);
        ruleDTO.setDepotId(1L);
        ruleDTO.setLogicalOperator(LogicalOperator.AND);
        ruleDTO.setDescription("Test rule");
        ruleDTO.setActive(true);
        ruleDTO.setSelectedOptionIds(new ArrayList<>(List.of(1L)));
        ruleDTO.setSelectedOptions(new ArrayList<>(List.of(optionDTO)));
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
        invalidDTO.setSelectedOptionIds(new ArrayList<>(List.of(1L)));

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

    @Test
    void testGetEligibilityRulesByProduct() {
        when(productRuleRepository.findByProductDepotIdProductIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(rule));
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        List<EligibilityRuleDTO> result = productRuleService.getEligibilityRulesByProduct(1L);

        assertThat(result).hasSize(1);
        verify(productRuleRepository).findByProductDepotIdProductIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void testGetEligibilityRulesByDepot() {
        when(productRuleRepository.findByProductDepotIdDepotIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(rule));
        when(ruleMapper.toDTO(rule)).thenReturn(ruleDTO);

        List<EligibilityRuleDTO> result = productRuleService.getEligibilityRulesByDepot(1L);

        assertThat(result).hasSize(1);
        verify(productRuleRepository).findByProductDepotIdDepotIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void testUpdateEligibilityRuleNotFound() {
        when(productRuleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productRuleService.updateEligibilityRule(999L, ruleDTO))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("not found");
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
