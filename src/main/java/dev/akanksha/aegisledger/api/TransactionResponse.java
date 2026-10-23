package dev.akanksha.aegisledger.api;

import dev.akanksha.aegisledger.domain.FinancialTransaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id, String idempotencyKey, UUID sourceAccountId, UUID destinationAccountId,
        BigDecimal amount, String currency, String status, String description, Instant createdAt
) {
    public static TransactionResponse from(FinancialTransaction tx) {
        return new TransactionResponse(tx.getId(), tx.getIdempotencyKey(), tx.getSourceAccountId(),
                tx.getDestinationAccountId(), tx.getAmount(), tx.getCurrency(), tx.getStatus().name(),
                tx.getDescription(), tx.getCreatedAt());
    }
}
