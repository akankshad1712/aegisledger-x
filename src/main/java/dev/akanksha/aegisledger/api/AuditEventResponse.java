package dev.akanksha.aegisledger.api;

import dev.akanksha.aegisledger.domain.AuditEvent;
import java.time.Instant;
import java.util.UUID;

public record AuditEventResponse(UUID id, UUID transactionId, String eventType, String details, Instant createdAt) {
    public static AuditEventResponse from(AuditEvent e) {
        return new AuditEventResponse(e.getId(), e.getTransactionId(), e.getEventType(), e.getDetails(), e.getCreatedAt());
    }
}
