package com.basworld_backend.mapper;

import com.basworld_backend.dto.AvailabilityWebhookDTO;
import com.basworld_backend.dto.ProductAvailabilityDTO;
import org.springframework.stereotype.Component;

@Component
public class AvailabilityWebhookMapper {

    public AvailabilityWebhookDTO toWebhookDTO(ProductAvailabilityDTO dto, String eventType) {
        AvailabilityWebhookDTO webhookDTO = new AvailabilityWebhookDTO();

        webhookDTO.setEventType(eventType);
        webhookDTO.setProductId(dto.getProductId());
        webhookDTO.setProductName(dto.getProductName());
        webhookDTO.setDepotId(dto.getDepotId());
        webhookDTO.setDepotName(dto.getDepotName());
        webhookDTO.setDepotLocation(dto.getDepotLocation());
        webhookDTO.setStockQuantity(dto.getStockQuantity());
        webhookDTO.setAvailable(dto.getAvailable());
        webhookDTO.setStatus(dto.getStatus());
        webhookDTO.setOfferingMode(dto.getOfferingMode());
        webhookDTO.setCost(dto.getCost());
        webhookDTO.setPrice(dto.getPrice());

        return webhookDTO;
    }
}
