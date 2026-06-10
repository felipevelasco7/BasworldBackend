package com.basworld_backend.controller;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.dto.RuleConditionOptionDTO;
import com.basworld_backend.entity.enums.LogicalOperator;
import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.service.ProductRuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EligibilityRuleControllerTest {

    @Mock
    private ProductRuleService productRuleService;

    private EligibilityRuleController controller;
    private EligibilityRuleDTO ruleDTO;
    private RuleConditionOptionDTO optionDTO;

    @BeforeEach
    void setUp() {
        controller = new EligibilityRuleController(productRuleService);

        optionDTO = new RuleConditionOptionDTO();
        optionDTO.setId(1L);
        optionDTO.setRuleConditionId(1L);
        optionDTO.setConditionDisplayName("Vehicle Type");
        optionDTO.setValue("truck");
        optionDTO.setDisplayName("Truck");

        ruleDTO = new EligibilityRuleDTO();
        ruleDTO.setId(1L);
        ruleDTO.setProductId(1L);
        ruleDTO.setProductName("Winter Tyre Set");
        ruleDTO.setDepotId(1L);
        ruleDTO.setDepotName("Amsterdam Central");
        ruleDTO.setLogicalOperator(LogicalOperator.AND);
        ruleDTO.setOfferingMode(OfferingMode.MANDATORY);
        ruleDTO.setDescription("Test rule");
        ruleDTO.setActive(true);
        ruleDTO.setSelectedOptionIds(new ArrayList<>(List.of(1L)));
        ruleDTO.setSelectedOptions(new ArrayList<>(List.of(optionDTO)));
    }

    @Test
    void testCreateEligibilityRule() {
        when(productRuleService.createEligibilityRule(any())).thenReturn(ruleDTO);

        var response = controller.createEligibilityRule(ruleDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getSelectedOptions()).hasSize(1);
    }

    @Test
    void testCreateEligibilityRuleConflict() {
        when(productRuleService.createEligibilityRule(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "already exists"));

        assertThatThrownBy(() -> controller.createEligibilityRule(ruleDTO))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testGetAllEligibilityRules_noFilter() {
        when(productRuleService.getAllEligibilityRules()).thenReturn(List.of(ruleDTO));

        var response = controller.getAllEligibilityRules(null, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        verify(productRuleService).getAllEligibilityRules();
    }

    @Test
    void testGetAllEligibilityRules_filterByProduct() {
        when(productRuleService.getEligibilityRulesByProduct(1L)).thenReturn(List.of(ruleDTO));

        var response = controller.getAllEligibilityRules(1L, null);

        assertThat(response.getBody()).hasSize(1);
        verify(productRuleService).getEligibilityRulesByProduct(1L);
    }

    @Test
    void testGetAllEligibilityRules_filterByDepot() {
        when(productRuleService.getEligibilityRulesByDepot(1L)).thenReturn(List.of(ruleDTO));

        var response = controller.getAllEligibilityRules(null, 1L);

        assertThat(response.getBody()).hasSize(1);
        verify(productRuleService).getEligibilityRulesByDepot(1L);
    }

    @Test
    void testGetAllEligibilityRules_filterByProductAndDepot() {
        when(productRuleService.getEligibilityRulesByProductAndDepot(1L, 1L)).thenReturn(List.of(ruleDTO));

        var response = controller.getAllEligibilityRules(1L, 1L);

        assertThat(response.getBody()).hasSize(1);
        verify(productRuleService).getEligibilityRulesByProductAndDepot(1L, 1L);
    }

    @Test
    void testGetEligibilityRuleById() {
        when(productRuleService.getEligibilityRuleById(1L)).thenReturn(ruleDTO);

        var response = controller.getEligibilityRuleById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getProductName()).isEqualTo("Winter Tyre Set");
    }

    @Test
    void testGetEligibilityRuleByIdNotFound() {
        when(productRuleService.getEligibilityRuleById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "not found"));

        assertThatThrownBy(() -> controller.getEligibilityRuleById(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testUpdateEligibilityRule() {
        when(productRuleService.updateEligibilityRule(any(), any())).thenReturn(ruleDTO);

        var response = controller.updateEligibilityRule(1L, ruleDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        verify(productRuleService).updateEligibilityRule(1L, ruleDTO);
    }

    @Test
    void testUpdateEligibilityRuleNotFound() {
        when(productRuleService.updateEligibilityRule(any(), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "not found"));

        assertThatThrownBy(() -> controller.updateEligibilityRule(999L, ruleDTO))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testDeleteEligibilityRule() {
        doNothing().when(productRuleService).deleteEligibilityRule(1L);

        var response = controller.deleteEligibilityRule(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(productRuleService).deleteEligibilityRule(1L);
    }

    @Test
    void testDeleteEligibilityRuleNotFound() {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "not found"))
                .when(productRuleService).deleteEligibilityRule(999L);

        assertThatThrownBy(() -> controller.deleteEligibilityRule(999L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void testCreateEligibilityRuleWithMultipleOptions() {
        RuleConditionOptionDTO option2 = new RuleConditionOptionDTO();
        option2.setId(2L);
        option2.setConditionDisplayName("Brand");
        option2.setValue("volvo");
        option2.setDisplayName("Volvo");

        EligibilityRuleDTO multiOptionDTO = new EligibilityRuleDTO();
        multiOptionDTO.setId(1L);
        multiOptionDTO.setProductId(1L);
        multiOptionDTO.setDepotId(1L);
        multiOptionDTO.setLogicalOperator(LogicalOperator.AND);
        multiOptionDTO.setOfferingMode(OfferingMode.OPT_IN);
        multiOptionDTO.setSelectedOptionIds(new ArrayList<>(List.of(1L, 2L)));
        multiOptionDTO.setSelectedOptions(new ArrayList<>(List.of(optionDTO, option2)));
        multiOptionDTO.setActive(true);

        when(productRuleService.createEligibilityRule(any())).thenReturn(multiOptionDTO);

        var response = controller.createEligibilityRule(multiOptionDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getSelectedOptions()).hasSize(2);
        assertThat(response.getBody().getLogicalOperator()).isEqualTo(LogicalOperator.AND);
    }
}
