package dev.akanksha.aegisledger.api;

import java.util.List;
import java.util.UUID;

public record VerificationResponse(UUID transactionId, boolean valid, int journalEntryCount,
                                   String totalDebits, String totalCredits, List<String> findings) {}
