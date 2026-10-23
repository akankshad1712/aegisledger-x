package dev.akanksha.aegisledger.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    private UUID id;
    @Column(name = "account_code", nullable = false, unique = true, length = 40)
    private String accountCode;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Account() {}

    public UUID getId() { return id; }
    public String getAccountCode() { return accountCode; }
    public String getCurrency() { return currency; }
    public Instant getCreatedAt() { return createdAt; }
}
