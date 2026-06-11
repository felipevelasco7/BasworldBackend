package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.EligibilityRuleDTO;
import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.entity.ProductRule;
import com.basworld_backend.entity.RuleConditionOption;
import com.basworld_backend.mapper.EligibilityRuleMapper;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRuleRepository;
import com.basworld_backend.repository.RuleConditionOptionRepository;
import com.basworld_backend.service.ProductRuleService;
import com.basworld_backend.service.WebSocketEventPublisher;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductRuleServiceImpl implements ProductRuleService {

    private final ProductRuleRepository productRuleRepository;
    private final RuleConditionOptionRepository ruleConditionOptionRepository;
    private final ProductDepotRepository productDepotRepository;
    private final EligibilityRuleMapper ruleMapper;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public ProductRuleServiceImpl(
            ProductRuleRepository productRuleRepository,
            RuleConditionOptionRepository ruleConditionOptionRepository,
            ProductDepotRepository productDepotRepository,
            EligibilityRuleMapper ruleMapper,
            WebSocketEventPublisher webSocketEventPublisher) {
        this.productRuleRepository = productRuleRepository;
        this.ruleConditionOptionRepository = ruleConditionOptionRepository;
        this.productDepotRepository = productDepotRepository;
        this.ruleMapper = ruleMapper;
        this.webSocketEventPublisher = webSocketEventPublisher;
    }

    @Override
    @Transactional
    public EligibilityRuleDTO createEligibilityRule(EligibilityRuleDTO ruleDTO) {
        ProductDepot productDepot = verifyProductDepotExists(ruleDTO.getProductId(), ruleDTO.getDepotId());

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
        rule.setOfferingMode(ruleDTO.getOfferingMode());
        rule.setSelectedOptions(resolveOptions(ruleDTO.getSelectedOptionIds()));

        ProductRule savedRule = productRuleRepository.save(rule);
        EligibilityRuleDTO savedDTO = ruleMapper.toDTO(savedRule);
        webSocketEventPublisher.publishCreateEvent("ELIGIBILITY_RULE", savedDTO);
        return savedDTO;
    }

    @Override
    public EligibilityRuleDTO getEligibilityRuleById(Long id) {
        return ruleMapper.toDTO(verifyRuleExists(id));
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

    @Override
    public List<EligibilityRuleDTO> getEligibilityRulesByProduct(Long productId) {
        return productRuleRepository.findByProductDepotIdProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(ruleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EligibilityRuleDTO> getEligibilityRulesByDepot(Long depotId) {
        return productRuleRepository.findByProductDepotIdDepotIdOrderByCreatedAtDesc(depotId)
                .stream()
                .map(ruleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EligibilityRuleDTO updateEligibilityRule(Long id, EligibilityRuleDTO ruleDTO) {
        ProductRule rule = verifyRuleExists(id);
        rule.setProductDepot(verifyProductDepotExists(ruleDTO.getProductId(), ruleDTO.getDepotId()));
        rule.setLogicalOperator(ruleDTO.getLogicalOperator());
        rule.setActive(ruleDTO.getActive() != null ? ruleDTO.getActive() : rule.getActive());
        rule.setDescription(ruleDTO.getDescription());
        rule.setOfferingMode(ruleDTO.getOfferingMode());

        if (ruleDTO.getSelectedOptionIds() != null) {
            rule.getSelectedOptions().clear();
            rule.getSelectedOptions().addAll(resolveOptions(ruleDTO.getSelectedOptionIds()));
        }

        ProductRule updatedRule = productRuleRepository.save(rule);
        EligibilityRuleDTO updatedDTO = ruleMapper.toDTO(updatedRule);
        webSocketEventPublisher.publishUpdateEvent("ELIGIBILITY_RULE", updatedDTO);
        return updatedDTO;
    }

    @Override
    public void deleteEligibilityRule(Long id) {
        ProductRule rule = verifyRuleExists(id);
        productRuleRepository.delete(rule);
        webSocketEventPublisher.publishDeleteEvent("ELIGIBILITY_RULE", id);
    }

    private List<RuleConditionOption> resolveOptions(List<Long> optionIds) {
        return optionIds.stream()
                .map(optionId -> ruleConditionOptionRepository.findById(optionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Condition option not found with id: " + optionId)))
                .collect(Collectors.toList());
    }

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
