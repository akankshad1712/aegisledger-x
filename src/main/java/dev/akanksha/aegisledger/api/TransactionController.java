package dev.akanksha.aegisledger.api;

import dev.akanksha.aegisledger.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) { this.service = service; }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody CreateTransactionRequest request) {
        return TransactionResponse.from(service.create(request));
    }

    @GetMapping("/transactions/{id}")
    public TransactionResponse get(@PathVariable UUID id) {
        return TransactionResponse.from(service.get(id));
    }

    @GetMapping("/transactions/{id}/journal")
    public java.util.List<JournalEntryResponse> journal(@PathVariable UUID id) {
        return service.journal(id).stream().map(JournalEntryResponse::from).toList();
    }

    @GetMapping("/transactions/{id}/timeline")
    public java.util.List<AuditEventResponse> timeline(@PathVariable UUID id) {
        return service.timeline(id).stream().map(AuditEventResponse::from).toList();
    }

    @GetMapping("/transactions/{id}/verification")
    public VerificationResponse verify(@PathVariable UUID id) {
        var result = service.verify(id);
        return new VerificationResponse(id, result.valid(), result.entryCount(),
                result.debits().toPlainString(), result.credits().toPlainString(), result.findings());
    }
}
