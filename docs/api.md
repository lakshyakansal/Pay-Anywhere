# API reference
Authenticated endpoints require `Authorization: Bearer <JWT>`.

- `POST /api/identity/auth/register` — `{ "email":"customer@example.com", "password":"at-least-10-chars", "fullName":"Example" }`
- `POST /api/identity/auth/login` — `{ "email":"customer@example.com", "password":"..." }`
- `POST /api/ledger/accounts` — `{ "currency":"USD" }`
- `GET /api/ledger/accounts`
- `GET /api/ledger/accounts/{accountId}/balance`
- `POST /api/payments/transfers` — `Idempotency-Key` header and body:
```json
{"sourceAccountId":"uuid","destinationAccountId":"uuid","amountMinor":1250,"currency":"USD","memo":"Demo transfer"}
```
Money uses integer minor units. FX and external rails are not implemented.
