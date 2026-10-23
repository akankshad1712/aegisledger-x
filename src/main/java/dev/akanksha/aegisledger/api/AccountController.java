package dev.akanksha.aegisledger.api;

import dev.akanksha.aegisledger.repository.AccountRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountRepository accounts;
    public AccountController(AccountRepository accounts) { this.accounts = accounts; }

    @GetMapping
    public List<AccountView> list() {
        return accounts.findAll().stream()
                .map(a -> new AccountView(a.getId(), a.getAccountCode(), a.getCurrency()))
                .toList();
    }

    public record AccountView(UUID id, String accountCode, String currency) {}
}
