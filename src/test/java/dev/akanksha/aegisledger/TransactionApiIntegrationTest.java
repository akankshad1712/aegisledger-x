package dev.akanksha.aegisledger;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.akanksha.aegisledger.api.CreateTransactionRequest;
import dev.akanksha.aegisledger.domain.Account;
import dev.akanksha.aegisledger.repository.AccountRepository;
import dev.akanksha.aegisledger.repository.JournalEntryRepository;
import dev.akanksha.aegisledger.repository.TransactionRepository;
import dev.akanksha.aegisledger.repository.AuditEventRepository;
import dev.akanksha.aegisledger.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.math.BigDecimal;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class TransactionApiIntegrationTest {
    @Autowired TransactionService service;
    @Autowired AccountRepository accounts;
    @Autowired JournalEntryRepository journals;
    @Autowired TransactionRepository transactions;
    @Autowired AuditEventRepository audits;

    private final UUID a = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private final UUID b = UUID.fromString("20000000-0000-0000-0000-000000000002");

    @BeforeEach
    void setup() {
        audits.deleteAll();
        journals.deleteAll();
        transactions.deleteAll();
        accounts.deleteAll();
        Account first = new AccountTestFactory().account(a, "TEST-001", "USD");
        Account second = new AccountTestFactory().account(b, "TEST-002", "USD");
        accounts.save(first);
        accounts.save(second);
    }

    @Test
    void postsBalancedJournalAndAuditEvent() {
        var req = new CreateTransactionRequest("test-key-1", a, b, new BigDecimal("25.00"), "USD", "test transfer");
        var tx = service.create(req);
        assertThat(tx.getStatus().name()).isEqualTo("POSTED");
        assertThat(service.journal(tx.getId())).hasSize(2);
        var verification = service.verify(tx.getId());
        assertThat(verification.valid()).isTrue();
        assertThat(verification.debits()).isEqualByComparingTo("25.00");
        assertThat(verification.credits()).isEqualByComparingTo("25.00");
        assertThat(service.timeline(tx.getId())).hasSize(1);
    }

    @Test
    void sameIdempotencyKeyAndSamePayloadReturnsOriginalTransaction() {
        var req = new CreateTransactionRequest("repeat-key", a, b, new BigDecimal("10.00"), "USD", "same");
        var first = service.create(req);
        var second = service.create(req);
        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(journals.countByTransactionId(first.getId())).isEqualTo(2);
    }

    @Test
    void reusingIdempotencyKeyWithDifferentPayloadIsRejected() {
        service.create(new CreateTransactionRequest("conflict-key", a, b, new BigDecimal("10.00"), "USD", "first"));
        assertThatThrownBy(() -> service.create(
                new CreateTransactionRequest("conflict-key", a, b, new BigDecimal("11.00"), "USD", "second")))
                .isInstanceOf(RuntimeException.class);
    }

    // Small test-only factory avoids exposing setters on the domain entity.
    static class AccountTestFactory {
        Account account(UUID id, String code, String currency) {
            try {
                var ctor = Account.class.getDeclaredConstructor();
                ctor.setAccessible(true);
                Account account = ctor.newInstance();
                set(account, "id", id);
                set(account, "accountCode", code);
                set(account, "currency", currency);
                set(account, "createdAt", java.time.Instant.now());
                return account;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        void set(Object target, String field, Object value) throws ReflectiveOperationException {
            var f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        }
    }
}
