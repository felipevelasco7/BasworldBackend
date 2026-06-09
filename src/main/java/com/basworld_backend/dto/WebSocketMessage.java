package com.basworld_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Generic WebSocket message for all CRUD events.
 * Sent to clients when any entity is created, updated, or deleted.
 *
 * This follows the single-responsibility principle: one message type
 * for all entity updates, with the payload being flexible (generic type).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage<T> {

    //Event type: CREATE, UPDATE, DELETE, REFRESH_ALL
    private String eventType;
    /**
     * Entity type: "PRODUCT", "CATEGORY", "ELIGIBILITY_RULE", etc.
     * Used by frontend to determine how to handle the update
     */
    private String entityType;
    private T data;
    private LocalDateTime timestamp;
}