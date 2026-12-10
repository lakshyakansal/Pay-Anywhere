# Operations runbook — local sandbox
Register a dedicated operations test account, then promote it locally:
```sql
UPDATE identity.users SET role='OPS' WHERE email='ops@payanywhere.local';
```
Sign out and sign in again so the JWT includes the updated role. Production role grants require MFA, approval, audit trails and separation of duties.

The starter intentionally exposes no public mint/deposit endpoint. Never add a publicly callable balance-edit API. Use controlled test fixtures with balanced journal entries for demo funding.

Payment states: PENDING, COMPLETED, REVIEW, FAILED. Incident response: pause transfer ingress, preserve logs/correlation IDs, reconcile payment rows against ledger entries, rotate suspected credentials, restore from tested backups, and document remediation.
