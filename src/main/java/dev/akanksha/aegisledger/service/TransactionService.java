package dev.akanksha.aegisledger.service;

import dev.akanksha.aegisledger.api.CreateTransactionRequest;
import dev.akanksha.aegisledger.domain.*;
import dev.akanksha.aegisledger.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {
    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final JournalEntryRepository journals;
    private final AuditEventRepository audits;

    public TransactionService(AccountRepository accounts, TransactionRepository transactions,
                              JournalEntryRepository journals, AuditEventRepository audits) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.journals = journals;
        this.audits = audits;
    }

    @Transactional
    public FinancialTransaction create(CreateTransactionRequest request) {
        var existing = transactions.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            FinancialTransaction prior = existing.get();
            if (!prior.getSourceAccountId().equals(request.sourceAccountId())
                    || !prior.getDestinationAccountId().equals(request.destinationAccountId())
                    || prior.getAmount().compareTo(request.amount()) != 0
                    || !prior.getCurrency().equals(request.currency())) {
                throw new IdempotencyConflictException("Idempotency key was already used with a different request.");
            }
            return prior;
        }

        if (request.sourceAccountId().equals(request.destinationAccountId())) {
            throw new IllegalArgumentException("Source and destination accounts must be different.");
        }
        Account source = accounts.findById(request.sourceAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found."));
        Account destination = accounts.findById(request.destinationAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found."));
        if (!source.getCurrency().equals(request.currency()) || !destination.getCurrency().equals(request.currency())) {
            throw new IllegalArgumentException("Transaction currency must match both account currencies.");
        }

        FinancialTransaction tx = new FinancialTransaction(request.idempotencyKey(), source.getId(),
                destination.getId(), request.amount(), request.currency(), request.description());
        try {
            transactions.saveAndFlush(tx);
        } catch (DataIntegrityViolationException ex) {
            // Handles a concurrent request racing on the unique idempotency constraint.
            throw new IdempotencyConflictException("Idempotency key already exists; retry by retrieving the original transaction.");
        }

        journals.save(new JournalEntry(tx.getId(), source.getId(), "DEBIT", request.amount(), request.currency()));
        journals.save(new JournalEntry(tx.getId(), destination.getId(), "CREDIT", request.amount(), request.currency()));
        audits.save(new AuditEvent(tx.getId(), "TRANSACTION_POSTED",
                "Journal posted with one debit and one credit; amount=" + request.amount() + " " + request.currency()));
        return tx;
    }

    @Transactional(readOnly = true)
    public FinancialTransaction get(UUID id) {
        return transactions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));
    }

    @Transactional(readOnly = true)
    public List<JournalEntry> journal(UUID id) {
        get(id);
        return journals.findByTransactionIdOrderByCreatedAtAsc(id);
    }

    @Transactional(readOnly = true)
    public List<AuditEvent> timeline(UUID id) {
        get(id);
        return audits.findByTransactionIdOrderByCreatedAtAsc(id);
    }

    @Transactional(readOnly = true)
    public VerificationSummary verify(UUID id) {
        get(id);
        List<JournalEntry> entries = journals.findByTransactionIdOrderByCreatedAtAsc(id);
        BigDecimal debits = entries.stream().filter(e -> e.getEntryType().equals("DEBIT"))
                .map(JournalEntry::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credits = entries.stream().filter(e -> e.getEntryType().equals("CREDIT"))
                .map(JournalEntry::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        var findings = new java.util.ArrayList<String>();
        if (entries.size() != 2) findings.add("Expected exactly two journal entries for the simple transfer model.");
        if (debits.compareTo(credits) != 0) findings.add("Journal debits do not equal credits.");
        if (entries.stream().anyMatch(e -> !e.getCurrency().equals(entries.isEmpty() ? "" : entries.get(0).getCurrency()))) {
            findings.add("Journal entries contain inconsistent currencies.");
        }
        return new VerificationSummary(entries.size(), debits, credits, findings);
    }

    public record VerificationSummary(int entryCount, BigDecimal debits, BigDecimal credits, List<String> findings) {
        public boolean valid() { return findings.isEmpty(); }
    }
}
