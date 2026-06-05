package com.basworld_backend.service;

import com.basworld_backend.dto.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service responsible for publishing WebSocket events to all connected clients.
 * follows the Observer pattern: when a CRUD operation occurs, we notify
 * all subscribers to that entity's topic.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * @param entityType The type of entity (e.g., "PRODUCT", "CATEGORY")
     * @param data The newly created entity
     */
    public <T> void publishCreateEvent(String entityType, T data) {
        publishEvent("CREATE", entityType, data);
    }

    public <T> void publishUpdateEvent(String entityType, T data) {
        publishEvent("UPDATE", entityType, data);
    }

    public <T> void publishDeleteEvent(String entityType, T data) {
        publishEvent("DELETE", entityType, data);
    }



    /**
     * Internal method that sends the message to the message broker.
     * The message is sent to the topic: /topic/{entityType}
     * All clients subscribed to this topic will receive it.
     * Destination format: /topic/{entityType}
     * Example: /topic/PRODUCT, /topic/CATEGORY, /topic/ELIGIBILITY_RULE
     */
    private <T> void publishEvent(String eventType, String entityType, T data) {
        try {
            WebSocketMessage<T> message = WebSocketMessage.<T>builder()
                    .eventType(eventType)
                    .entityType(entityType)
                    .data(data)
                    .timestamp(LocalDateTime.now())
                    .build();

            String destination = "/topic/" + entityType;

            messagingTemplate.convertAndSend(destination, message);

            //log.debug("Published {} event for {} to {}", eventType, entityType, destination);
        } catch (Exception e) {
            log.error("Failed to publish WebSocket event", e);
        }
    }
}