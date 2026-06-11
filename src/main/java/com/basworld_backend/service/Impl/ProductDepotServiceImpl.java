package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.*;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.Depot;
import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.entity.ProductDepotId;
import com.basworld_backend.mapper.AvailabilityWebhookMapper;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.ProductRuleRepository;
import com.basworld_backend.service.ProductAvailabilityWebhookService;
import com.basworld_backend.service.ProductDepotService;
import com.basworld_backend.service.WebSocketEventPublisher;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductDepotServiceImpl implements ProductDepotService {

    private final ProductDepotRepository productDepotRepository;
    private final DepotRepository depotRepository;
    private final ProductRepository productRepository;
    private final ProductRuleRepository productRuleRepository;
    private final WebSocketEventPublisher webSocketEventPublisher;
    private final AvailabilityWebhookMapper availabilityWebhookMapper;
    private final ProductAvailabilityWebhookService productAvailabilityWebhookService;

    public ProductDepotServiceImpl(ProductDepotRepository productDepotRepository, DepotRepository depotRepository, ProductRepository productRepository, ProductRuleRepository productRuleRepository, WebSocketEventPublisher webSocketEventPublisher, AvailabilityWebhookMapper availabilityWebhookMapper, ProductAvailabilityWebhookService productAvailabilityWebhookService) {
        this.productDepotRepository = productDepotRepository;
        this.depotRepository = depotRepository;
        this.productRepository = productRepository;
        this.productRuleRepository = productRuleRepository;
        this.webSocketEventPublisher = webSocketEventPublisher;
        this.availabilityWebhookMapper = availabilityWebhookMapper;
        this.productAvailabilityWebhookService = productAvailabilityWebhookService;
    }

    @Override
    @Transactional
    public List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(ProductFilterDTO filter) {
        List<ProductDepot> productDepots = productDepotRepository.findAll();

        if (filter.getName() != null) {
            productDepots.removeIf(productDepot -> productDepot.getProduct() == null || productDepot.getProduct().getName() == null ||
                    !productDepot.getProduct().getName()
                            .toLowerCase()
                            .contains(filter.getName().toLowerCase())
            );
        }

        if (filter.getDepotName() != null) {
            productDepots.removeIf(productDepot ->
                    productDepot.getDepot() == null ||
                            productDepot.getDepot().getName() == null ||
                            !productDepot.getDepot().getName().equals(filter.getDepotName())
            );
        }

        if (filter.getAvailable() != null) {
            productDepots.removeIf(productDepot ->
                    productDepot.getAvailable() != filter.getAvailable()
            );
        }

        List<ProductAvailabilityDTO> result = new ArrayList<>();

        for (ProductDepot productDepot : productDepots) {
            ProductAvailabilityDTO dto = getAvailabilityDTO(productDepot);

            result.add(dto);
        }

        return result;
    }

    @Override
    public ProductAvailabilityDTO createProductDepot(ProductDepotCreationDTO dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with id: " + dto.getProductId()));

        Depot depot = depotRepository.findById(dto.getDepotId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Depot not found with id: " + dto.getDepotId()));

        ProductDepot productDepot = makeProductDepot(dto, product, depot);

        ProductDepot savedProductDepot = productDepotRepository.save(productDepot);

        ProductAvailabilityDTO availabilityDTO = getAvailabilityDTO(savedProductDepot);

        webSocketEventPublisher.publishCreateEvent("PRODUCT_DEPOT", availabilityDTO);

        AvailabilityWebhookDTO webhookDTO =
                availabilityWebhookMapper.toWebhookDTO(availabilityDTO, "CREATED");

        productAvailabilityWebhookService.sendAvailabilityCreated(webhookDTO);

        return availabilityDTO;
    }

    @Transactional
    @Override
    public ProductAvailabilityDTO updateProductDepotDetails(ProductDepotUpdateDTO dto, Long productId, Long depotId) {
        Optional<ProductDepot> productDepotRelationToBeEdited = productDepotRepository
                .findById_ProductIdAndId_DepotId(productId, depotId);

        if (productDepotRelationToBeEdited.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product-depot relation not found for product " + productId + " and depot " + depotId);
        }

        ProductDepot productDepotFoundEntity = productDepotRelationToBeEdited.get();

        productDepotFoundEntity.setAvailable(dto.getAvailable());
        productDepotFoundEntity.setStockQuantity(dto.getStockQuantity());
        productDepotFoundEntity.setStatus(dto.getStatus());
        productDepotFoundEntity.setCost(dto.getCost());
        productDepotFoundEntity.setPrice(dto.getPrice());

        ProductDepot savedProductDepot = productDepotRepository.save(productDepotFoundEntity);

        ProductAvailabilityDTO availabilityDTO = getAvailabilityDTO(savedProductDepot);

        webSocketEventPublisher.publishUpdateEvent("PRODUCT_DEPOT", availabilityDTO);

        AvailabilityWebhookDTO webhookDTO =
                availabilityWebhookMapper.toWebhookDTO(availabilityDTO, "UPDATED");

        productAvailabilityWebhookService.sendAvailabilityUpdated(webhookDTO);

        return availabilityDTO;
    }

    @Transactional
    @Override
    public void deleteProductDepot(Long productId, Long depotId) {
        Optional<ProductDepot> productDepotRelationToBeDeleted = productDepotRepository
                .findById_ProductIdAndId_DepotId(productId, depotId);

        if (productDepotRelationToBeDeleted.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product-depot relation not found for product " + productId + " and depot " + depotId);
        }

        ProductDepot productRelationToBeDeleted = productDepotRelationToBeDeleted.get();
        long eligibilityRules = productRuleRepository.countByProductDepotIdProductIdAndProductDepotIdDepotId(productId, depotId);
        if (eligibilityRules > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete product availability for product '" + productRelationToBeDeleted.getProduct().getName()
                            + "' in depot '" + productRelationToBeDeleted.getDepot().getName() + "': "
                            + eligibilityRules + " eligibility rule(s) depend on it. Delete those rules first."
            );
        }

        ProductAvailabilityDTO availabilityDTO = getAvailabilityDTO(productRelationToBeDeleted);

        AvailabilityWebhookDTO webhookDTO =
                availabilityWebhookMapper.toWebhookDTO(availabilityDTO, "DELETED");

        productDepotRepository.delete(productRelationToBeDeleted);

        webSocketEventPublisher.publishDeleteEvent("PRODUCT_DEPOT", productRelationToBeDeleted.getId());

        productAvailabilityWebhookService.sendAvailabilityDeleted(webhookDTO);

    }

    private static ProductDepot makeProductDepot(ProductDepotCreationDTO dto, Product product, Depot depot) {
        ProductDepotId id = new ProductDepotId();
        id.setProductId(product.getId());
        id.setDepotId(depot.getId());
        ProductDepot productDepot = new ProductDepot();
        productDepot.setId(id);
        productDepot.setProduct(product);
        productDepot.setDepot(depot);
        productDepot.setAvailable(dto.getAvailable());
        productDepot.setStockQuantity(dto.getStockQuantity());
        productDepot.setStatus(dto.getStatus());
        productDepot.setCost(dto.getCost());
        productDepot.setPrice(dto.getPrice());
        return productDepot;
    }

    private static ProductAvailabilityDTO getAvailabilityDTO(ProductDepot productDepot) {
        ProductAvailabilityDTO dto = new ProductAvailabilityDTO();

        dto.setProductId(productDepot.getProduct().getId());
        dto.setProductName(productDepot.getProduct().getName());
        dto.setProductStatus(productDepot.getProduct().getStatus().name());

        dto.setDepotId(productDepot.getDepot().getId());
        dto.setDepotName(productDepot.getDepot().getName());
        dto.setDepotLocation(productDepot.getDepot().getLocation());

        dto.setStockQuantity(productDepot.getStockQuantity());
        dto.setAvailable(productDepot.getAvailable());
        dto.setStatus(productDepot.getStatus() != null ? productDepot.getStatus().name() : null);
        dto.setPrice(productDepot.getPrice());
        dto.setCost(productDepot.getCost());

        if (productDepot.getEligibilityRules() != null) {
            productDepot.getEligibilityRules().stream()
                    .findFirst()
                    .ifPresent(rule -> {
                        if (rule.getOfferingMode() != null) {
                            dto.setOfferingMode(rule.getOfferingMode().name());
                        }
                    });
        }

        return dto;
    }
}
