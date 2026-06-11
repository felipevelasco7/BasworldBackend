package com.basworld_backend.service;

import com.basworld_backend.dto.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public <T> void publishCreateEvent(String entityType, T data) {
        publishEvent("CREATE", entityType, data);
    }

    public <T> void publishUpdateEvent(String entityType, T data) {
        publishEvent("UPDATE", entityType, data);
    }

    public <T> void publishDeleteEvent(String entityType, T data) {
        publishEvent("DELETE", entityType, data);
    }

    private <T> void publishEvent(String eventType, String entityType, T data) {
        try {
            WebSocketMessage<T> message = WebSocketMessage.<T>builder()
                    .eventType(eventType)
                    .entityType(entityType)
                    .data(data)
                    .timestamp(LocalDateTime.now())
                    .build();
            messagingTemplate.convertAndSend("/topic/" + entityType, message);
        } catch (Exception e) {
            log.error("Failed to publish WebSocket event", e);
        }
    }
}
