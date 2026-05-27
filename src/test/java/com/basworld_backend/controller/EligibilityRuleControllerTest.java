package com.basworld_backend.controller;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.dto.RuleConditionDTO;
import com.basworld_backend.entity.enums.ConditionType;
import com.basworld_backend.entity.enums.LogicalOperator;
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
    private RuleConditionDTO conditionDTO;

    @BeforeEach
    void setUp() {
        controller = new EligibilityRuleController(productRuleService);

        conditionDTO = new RuleConditionDTO();
        conditionDTO.setId(1L);
        conditionDTO.setConditionType(ConditionType.VEHICLE_TYPE);
        conditionDTO.setValue("TRUCK");
        conditionDTO.setDescription("Only trucks");

        ruleDTO = new EligibilityRuleDTO();
        ruleDTO.setId(1L);
        ruleDTO.setProductId(1L);
        ruleDTO.setProductName("Winter Tyre Set");
        ruleDTO.setDepotId(1L);
        ruleDTO.setDepotName("Amsterdam Central");
        ruleDTO.setLogicalOperator(LogicalOperator.AND);
        ruleDTO.setDescription("Test rule");
        ruleDTO.setActive(true);
        ruleDTO.setConditions(new ArrayList<>(Arrays.asList(conditionDTO)));
    }

    @Test
    void testCreateEligibilityRule() {
        when(productRuleService.createEligibilityRule(any())).thenReturn(ruleDTO);

        var response = controller.createEligibilityRule(ruleDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getConditions()).hasSize(1);
    }

    @Test
    void testCreateEligibilityRuleConflict() {
        when(productRuleService.createEligibilityRule(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "already exists"));

        assertThatThrownBy(() -> controller.createEligibilityRule(ruleDTO))
                .isInstanceOf(ResponseStatusException.class);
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
    void testGetAllEligibilityRules() {
        when(productRuleService.getAllEligibilityRules())
                .thenReturn(Arrays.asList(ruleDTO));

        var response = controller.getAllEligibilityRules();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getId()).isEqualTo(1L);
    }

    @Test
    void testGetEligibilityRulesByProduct() {
        when(productRuleService.getEligibilityRulesByProduct(1L))
                .thenReturn(Arrays.asList(ruleDTO));

        var response = controller.getEligibilityRulesByProduct(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        verify(productRuleService).getEligibilityRulesByProduct(1L);
    }

    @Test
    void testGetEligibilityRulesByDepot() {
        when(productRuleService.getEligibilityRulesByDepot(1L))
                .thenReturn(Arrays.asList(ruleDTO));

        var response = controller.getEligibilityRulesByDepot(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        verify(productRuleService).getEligibilityRulesByDepot(1L);
    }

    @Test
    void testGetEligibilityRulesByProductAndDepot() {
        when(productRuleService.getEligibilityRulesByProductAndDepot(1L, 1L))
                .thenReturn(Arrays.asList(ruleDTO));

        var response = controller.getEligibilityRulesByProductAndDepot(1L, 1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        verify(productRuleService).getEligibilityRulesByProductAndDepot(1L, 1L);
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
    void testActivateEligibilityRule() {
        doNothing().when(productRuleService).activateEligibilityRule(1L);

        var response = controller.activateEligibilityRule(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(productRuleService).activateEligibilityRule(1L);
    }

    @Test
    void testDeactivateEligibilityRule() {
        doNothing().when(productRuleService).deactivateEligibilityRule(1L);

        var response = controller.deactivateEligibilityRule(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(productRuleService).deactivateEligibilityRule(1L);
    }

    @Test
    void testCreateEligibilityRuleWithMultipleConditions() {
        RuleConditionDTO condition2 = new RuleConditionDTO();
        condition2.setConditionType(ConditionType.BRAND);
        condition2.setValue("Volvo");

        EligibilityRuleDTO multiConditionDTO = new EligibilityRuleDTO();
        multiConditionDTO.setId(1L);
        multiConditionDTO.setProductId(1L);
        multiConditionDTO.setDepotId(1L);
        multiConditionDTO.setLogicalOperator(LogicalOperator.AND);
        multiConditionDTO.setConditions(new ArrayList<>(Arrays.asList(conditionDTO, condition2)));
        multiConditionDTO.setActive(true);

        when(productRuleService.createEligibilityRule(any())).thenReturn(multiConditionDTO);

        var response = controller.createEligibilityRule(multiConditionDTO);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getConditions()).hasSize(2);
        assertThat(response.getBody().getLogicalOperator()).isEqualTo(LogicalOperator.AND);
    }
}