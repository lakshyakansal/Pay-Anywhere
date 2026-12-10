# Security baseline and known gaps
Implemented: BCrypt, signed short-lived JWTs, authentication filters, role claims, validation, positive-amount DB constraints, integer minor-unit money, unique idempotency keys, and a local internal posting secret.

Not production ready. Before a real pilot: adopt managed OIDC/MFA/key rotation, workload identity and mTLS, transaction-level locking, outbox/inbox and consumer deduplication, strict ownership validation for both transfer accounts, immutable ledger controls, reconciliation, sanctions/KYC/AML vendor workflows, encryption/KMS, WAF/rate limits, privacy/data residency, SAST/DAST/SBOM, penetration testing, disaster recovery and independent compliance review.
