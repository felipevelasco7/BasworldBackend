package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.AvailabilityWebhookDTO;
import com.basworld_backend.service.ProductAvailabilityWebhookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class ProductAvailabilityWebhookServiceImpl implements ProductAvailabilityWebhookService {

    private final RestClient restClient;
    private final String webhookUrl;

    public ProductAvailabilityWebhookServiceImpl(
            RestClient restClient,
            @Value("${webhook.product-availability-url:}") String webhookUrl) {
        this.restClient = restClient;
        this.webhookUrl = webhookUrl;
    }

    @Override
    public void sendAvailabilityCreated(AvailabilityWebhookDTO dto) {
        send(dto);
    }

    @Override
    public void sendAvailabilityUpdated(AvailabilityWebhookDTO dto) {
        send(dto);
    }

    @Override
    public void sendAvailabilityDeleted(AvailabilityWebhookDTO dto) {
        send(dto);
    }

    private void send(AvailabilityWebhookDTO dto) {
        if (!StringUtils.hasText(webhookUrl)) {
            return;
        }

        try {
            restClient.post()
                    .uri(webhookUrl)
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Failed to send product availability webhook to {}", webhookUrl, e);
        }
    }
}
