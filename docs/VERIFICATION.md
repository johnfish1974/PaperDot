# Verification

Locally verified on Windows (synthetic test data only):
- Four Python tests: duplicate/conflict, invalid category, ciphertext tampering, Java encrypted transport for all five categories.
- Two JVM tests: task mail payload/privacy and hub queue counters.
- Android public development APK built with SDK android-37.0 and Build Tools 36.0.0; manifest, DEX, launcher resources, permission set and v2/v3 signature verified.
- No release-signing keys, APKs or personal configuration in this source release.

GitHub Actions workflow included. Its first hosted run remains pending; local verification does not establish hosted CI success.
