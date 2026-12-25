# Roadmap

## MVP — 0.5
- [x] Local capture and categorized inbox
- [x] Explicit private LAN pairing, queue, Markdown output, safe duplicate/conflict behavior
- [x] Configurable email draft hand-off
- [x] Local Windows build and synthetic tests
- [ ] Hosted CI first green run and independently verified physical-device demo
- [ ] UI labels and accessibility review on e-ink hardware

## 0.6 — Reliability and privacy
- Safe key rotation/re-pairing; device identity and peer changes
- Durable outbox with retry backoff, UUID-based idempotency and explicit conflict workflow
- Android storage/retention review; threat model review and replay/rate-limit handling

## 0.7 — Desktop ergonomics
- Windows receiver setup/status wizard and guided firewall diagnostics
- Read-only import/export for synthetic files, optional offline ASR/OCR evaluation.
- Keep proprietary integrations optional; no automatic mail or cloud upload by default.

Ideas are not implemented or committed release dates.
