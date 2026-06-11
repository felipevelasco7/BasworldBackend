package com.basworld_backend.service;

import com.basworld_backend.dto.AvailabilityWebhookDTO;

public interface ProductAvailabilityWebhookService {
    void sendAvailabilityCreated(AvailabilityWebhookDTO dto);
    void sendAvailabilityUpdated(AvailabilityWebhookDTO dto);
    void sendAvailabilityDeleted(AvailabilityWebhookDTO dto);
}
