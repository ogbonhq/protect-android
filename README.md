# Ogbon Agent Protection — Android SDK

Official sample application, integration guide, release notes, and issue tracker for the **Ogbon Agent Protection Android SDK** (`com.ogbon:protect-android`).

> **Note on distribution:** The compiled, hardware-attested Ogbon Android SDK binary (`.aar` + native Rust anti-tamper core) is distributed via Ogbon's private Maven registry at `https://pkg.ogbon.com/maven`. Generate a read-only download token anytime in your dashboard at **[my.ogbon.com/agent/keys](https://my.ogbon.com/agent/keys)**.

## Capabilities

- **Hardware-attested device integrity:** Native Rust JNI probes (Magisk, KernelSU, Zygisk, Frida, Xposed/LSPosed, QEMU/BlueStacks/Genymotion emulators, cloned containers, debugger attachment, APK signing-cert pinning) + Google Play Integrity & Keystore/StrongBox checks.
- **Sealed X25519 telemetry (`OGB4`):** End-to-end encrypted device telemetry envelopes with adaptive Proof-of-Work and zero false positives for TalkBack, password managers, or developer USB debugging.
- **Proof of Human Intent (`ogbon-intent-v1`):** Hardware-backed Android Keystore (StrongBox preferred, TEE fallback) ECDSA P-256 `BiometricPrompt.CryptoObject` (`UV=true`) signing with Ed25519 signed audit receipts.
- **Privacy-first email domain intelligence:** Catch disposable/throwaway domains (`mailinator.com`, etc.) with `OgbonUser(emailDomain = ...)` without ever transmitting raw customer email addresses.
- **Live Map presence & native trust badge:** Automatic 25s foreground heartbeats + instant `leave` on app background, plus a one-line native `"Protected by Ogbon"` badge (`OgbonProtect.attachBadge(this)`) hydrated live from your dashboard settings.

## Requirements

- Android 7.0+ (`minSdk = 24`), `compileSdk = 35`
- Kotlin 1.9+ / Java 17
- An Ogbon public key (`ogb_pub_live_...` or `ogb_pub_test_...`) and a read-only SDK download token (`ogb_pkg_...`) from **[my.ogbon.com/agent/keys](https://my.ogbon.com/agent/keys)**

---

## Quickstart (3 Minutes)

### 1. Add the Ogbon Maven repository (`settings.gradle.kts`)

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://pkg.ogbon.com/maven")
            credentials {
                username = "ogbon"
                password = providers.gradleProperty("ogbonPkgToken")
                    .orElse(providers.environmentVariable("OGBON_PKG_TOKEN"))
                    .get()
            }
        }
    }
}
```

Add `ogbonPkgToken=ogb_pkg_...` to `~/.gradle/gradle.properties` (or set `OGBON_PKG_TOKEN` in CI secrets). Never commit your token to source control.

### 2. Add the dependency (`app/build.gradle.kts`)

```kotlin
dependencies {
    implementation("com.ogbon:protect-android:1.1.0")
}
```

### 3. Initialize once in `Application.onCreate()`

```kotlin
import android.app.Application
import com.ogbon.protect.OgbonProtect
import com.ogbon.protect.core.OgbonConfig

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        OgbonProtect.init(
            application = this,
            publicKey = "ogb_pub_live_...",
            config = OgbonConfig(
                autoEnforce = true,
                autoTrackLifecycle = true,
                autoLaunchCheck = true,
            ),
        )
    }
}
```

### 4. Protect sensitive actions

#### Standard check (with privacy-first email domain intelligence)

```kotlin
import com.ogbon.protect.OgbonProtect
import com.ogbon.protect.core.OgbonUser

val verdict = OgbonProtect.check(
    action = "signup",
    user = OgbonUser(emailDomain = "gmail.com"), // domain-only, zero PII
)
if (verdict.isAllowed) {
    // Send verdict.token in X-Ogbon-Token to your backend and redeem via POST /v1/protect/verdicts
    api.submitSignup(payload, ogbonToken = verdict.token)
}
```

#### High-value actions with Hardware Proof of Human Intent (`UV=true`)

For transfers, payouts, or loan applications where your Intent Policy requires biometric confirmation:

```kotlin
// Inside a FragmentActivity
val verdict = OgbonProtect.checkWithIntentProof(
    activity = this,
    action = "transfer",
    params = mapOf("amount" to 25000, "currency" to "USD"),
    promptTitle = "Confirm $250.00 transfer",
)

if (verdict.isAllowed && verdict.uvVerified) {
    // verdict.provenance == "proven_human"
    // verdict.intentReceipt is an offline-verifiable Ed25519 JWS receipt
    api.executeTransfer(payload, ogbonToken = verdict.token)
}
```

#### Optional: Attach the native `"Protected by Ogbon"` badge

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    OgbonProtect.attachBadge(this) // hydrates theme, corner & enabled state from dashboard settings
}
```

### 5. Redeem the token on your backend (`POST /v1/protect/verdicts`)

```bash
curl https://api.ogbon.com/v1/protect/verdicts \
  -H "Authorization: Bearer $OGBON_SECRET_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "token": "<X-Ogbon-Token from Android app>",
    "action": "transfer",
    "params": {"amount": 25000, "currency": "USD"}
  }'
```

---

## Running the Sample App

1. Generate a read-only `ogb_pkg_...` token at **[my.ogbon.com/agent/keys](https://my.ogbon.com/agent/keys)** → **Private SDK registry**.
2. Set `OGBON_PKG_TOKEN=ogb_pkg_...` in your shell or add `ogbonPkgToken=ogb_pkg_...` to `local.properties`.
3. Build and install:
   ```bash
   ./gradlew :sample-app:assembleDebug
   ```
4. Launch the app and paste your `ogb_pub_live_...` or `ogb_pub_test_...` key into the top card to run live checks, test throwaway email domain rules, and trigger hardware biometric Proof of Human Intent.

## Support & Security

- Dashboard & documentation: **[https://my.ogbon.com](https://my.ogbon.com)** · **[https://ogbon.com](https://ogbon.com)**
- Bug reports & SDK feature requests: open an issue in this repository.
- Security disclosures: `security@ogbon.com`
