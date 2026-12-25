# Initial issue suggestions (not filed automatically)

1. **Secure re-pairing and key rotation** — Revoke old peer; never send queued notes to an unapproved host. Acceptance: stale key fails and queue remains local.
2. **UUID-led idempotency and conflict workflow** — Same UUID with altered timestamp/content must not silently produce a second record. Acceptance: deterministic conflict, no overwrite; test retries.
3. **Windows receiver setup and diagnostics** — Show private address, pairing state and safe shutdown without exposing key in logs. Acceptance: user-selected vault, no public bind, synthetic connectivity tests.
4. **Android e-ink accessibility and language pass** — Test large-font readability, keyboard navigation and rotation on physical hardware. Acceptance: synthetic test checklist, no personal screenshots.
5. **Document privacy and improve protocol defenses** — Evaluate replay limits, rate limiting, storage protection and retention. Acceptance: threat model, negative tests and no automatic external transmission.
