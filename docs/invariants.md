# Financial invariants

Implemented for the current simple transfer model:
- A posted transfer has exactly two journal entries.
- One entry is a debit and one is a credit.
- Total debits equal total credits.
- The transaction's two accounts differ.
- Account currencies match the transaction currency.
- Repeating an identical request with the same idempotency key returns the original transaction.
- Reusing the key with a different amount/account/currency is rejected.

Not implemented yet:
- Account balance and overdraft invariants.
- Cross-currency settlement rules.
- Distributed exactly-once effects across multiple systems.
- Full historical replay and reconciliation across external systems.
