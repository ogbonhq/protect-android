# Changelog

All notable releases of `com.ogbon:protect-android` and `com.ogbon:protect-core` published to `https://pkg.ogbon.com/maven`.

## [1.1.0] - 2026-12-14

### Added
- **Hardware Proof of Human Intent (`ogbon-intent-v1`):** Added `OgbonProtect.proveIntent()` and `OgbonProtect.checkWithIntentProof()` using Android Keystore (StrongBox preferred with hardware TEE fallback) ECDSA P-256 + `BiometricPrompt.CryptoObject` (`UV=true`).
- **Intent Provenance & Receipts on `OgbonVerdict`:** Added `provenance`, `uvVerified`, `hardwareKeyId`, `intentReceipt`, `intentChain`, and `challenge` (`requiresIntentProof`).
- **Privacy-first Email Domain Intelligence:** Added `OgbonUser(emailDomain = ...)` (automatically strips local-part PII if given an address) and `OgbonVerdict.emailDomain` (`domain`, `classification`, `isDisposable`).
- **Native `"Protected by Ogbon"` Badge:** Added `OgbonProtectedBadgeView` and one-line `OgbonProtect.attachBadge(activity)` automatically synced with organization badge config via `GET /v1/protect/config`.
- **Live Map Presence Heartbeats:** Emits 25s foreground `heartbeat` beacons and immediate `leave` beacons when the app moves to the background.
- **Per-Key App Allowlist Header:** Automatically sends `X-Ogbon-App-Id: <packageName>` on all SDK endpoints.
- **Release Hardening:** R8 minification enabled on release AARs with `-Xstring-concat=inline` for full Android API 24+ ART compatibility.

## [1.0.0] - 2026-12-11

### Added
- Initial release of `com.ogbon:protect-android` and `com.ogbon:protect-core`.
- Native Rust JNI integrity probes (root, Magisk, KernelSU, Zygisk, Frida, Xposed/LSPosed, emulators, cloned containers, debugger, APK cert pinning) across `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`.
- `OGB4` X25519 sealed telemetry envelopes, Play Integrity attestation, touch/IMU behavioral kinematics, `OgbonProtectInterceptor`, `OgbonChallengeDialog`, and `OgbonQuarantineActivity`.
