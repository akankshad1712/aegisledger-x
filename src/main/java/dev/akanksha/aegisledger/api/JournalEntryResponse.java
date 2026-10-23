package dev.akanksha.aegisledger.api;

import dev.akanksha.aegisledger.domain.JournalEntry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record JournalEntryResponse(UUID id, UUID transactionId, UUID accountId, String entryType,
                                   BigDecimal amount, String currency, Instant createdAt) {
    public static JournalEntryResponse from(JournalEntry e) {
        return new JournalEntryResponse(e.getId(), e.getTransactionId(), e.getAccountId(),
                e.getEntryType(), e.getAmount(), e.getCurrency(), e.getCreatedAt());
    }
}
