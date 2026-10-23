package dev.akanksha.aegisledger.repository;

import dev.akanksha.aegisledger.domain.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {
    List<JournalEntry> findByTransactionIdOrderByCreatedAtAsc(UUID transactionId);
    long countByTransactionId(UUID transactionId);
}
