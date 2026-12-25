# Release checklist
- [x] Original source subset only; remove private package docs, signed binaries and private signing configuration.
- [x] Optional user-supplied mailbox and selected vault, no personal defaults.
- [x] Original Java/Python source and original icon only; external libraries are dependencies, not vendored. Android SDK is a build tool; Python cryptography is dual Apache-2.0/BSD-3-Clause, separately licensed and installed by users. No third-party models or Onyx SDK copied. MIT is the proposed license for the project's original code/assets only.
- [ ] Confirm copyright/licensing attribution before publishing; enable repository security reporting if offered.
- [ ] Build public-source Android APK with current documented SDK, verify signing and manifest, smoke-test e-ink device, permission handling, connection/retry and mail composer with synthetic data. No signed release supplied.
- [ ] Review protocol at-rest storage, replay/idempotency edge cases, rate limits, key rotation and re-pairing before broader rollout. Review Android target API before app-store distribution.
- [ ] Keep release binaries and signing materials out of source history. Publish only files from this sanitized snapshot.

## Snapshot verification
Four Python synthetic tests passed, including Java receiver transport across all five note categories; two JVM tests passed (DotMail and HubStatus). Public Windows debug APK built with Android SDK android-37.0 and Build Tools 36.0.0; v2/v3 signature, manifest, DEX, launcher and permissions verified. Device install and smoke test not performed.
