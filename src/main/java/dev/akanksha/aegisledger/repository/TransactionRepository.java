package dev.akanksha.aegisledger.repository;

import dev.akanksha.aegisledger.domain.FinancialTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<FinancialTransaction, UUID> {
    Optional<FinancialTransaction> findByIdempotencyKey(String idempotencyKey);
}
