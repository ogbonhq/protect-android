package com.ogbon.protect.sample

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.ogbon.protect.OgbonProtect
import com.ogbon.protect.core.OgbonConfig
import com.ogbon.protect.core.OgbonRuleMatch
import com.ogbon.protect.core.OgbonSignal
import com.ogbon.protect.core.OgbonUser
import com.ogbon.protect.core.OgbonVerdict
import com.ogbon.protect.ui.OgbonChallengeDialog
import kotlinx.coroutines.launch

private val OgbBg = Color(0xFF0E0E0E)
private val OgbSurface = Color(0xFF141414)
private val OgbBorder = Color(0x28FFFFFF)
private val OgbText = Color(0xFFF2F2F2)
private val OgbMuted = Color(0x9EFFFFFF)
private val OgbBlue = Color(0xFF4489FF)
private val OgbGood = Color(0xFF3DDC84)
private val OgbWarn = Color(0xFFFFB74D)
private val OgbBad = Color(0xFFFF6B6B)

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = OgbBg,
                    surface = OgbSurface,
                    primary = OgbText,
                    onPrimary = OgbBg,
                    onBackground = OgbText,
                    onSurface = OgbText,
                ),
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = OgbBg) {
                    SampleDashboard(
                        onApplyPublicKey = { newKey ->
                            if (newKey.startsWith("ogb_pub_")) {
                                OgbonProtect.init(
                                    application = application,
                                    publicKey = newKey,
                                    config = OgbonConfig(
                                        autoEnforce = true,
                                        fetchRemoteConfig = true,
                                        debug = true,
                                    ),
                                )
                            }
                        },
                        onProveTransfer = {
                            OgbonProtect.checkWithIntentProof(
                                activity = this,
                                action = "transfer",
                                params = mapOf("amount" to 25000, "currency" to "USD"),
                                promptTitle = "Confirm $250.00 transfer",
                                promptSubtitle = "Signed with your device hardware key",
                            )
                        },
                        onPreviewChallenge = { verdict ->
                            OgbonChallengeDialog.show(
                                activity = this,
                                verdict = verdict,
                                onSubmitCode = {},
                            )
                        },
                    )
                }
            }
        }
        // One-line native "Protected by Ogbon" badge hydrated from dashboard settings
        OgbonProtect.attachBadge(this)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SampleDashboard(
    onApplyPublicKey: (String) -> Unit,
    onProveTransfer: suspend () -> OgbonVerdict,
    onPreviewChallenge: (OgbonVerdict) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var publicKey by remember { mutableStateOf(SampleApplication.DEFAULT_PUBLIC_KEY) }
    var lastVerdict by remember { mutableStateOf<OgbonVerdict?>(null) }
    var inspection by remember { mutableStateOf<OgbonProtect.InspectionSnapshot?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf("Ready · Ogbon Protect Android SDK v${OgbonConfig.SDK_VERSION}") }

    LaunchedEffect(Unit) {
        OgbonProtect.recordScreen("/sample/dashboard")
        runCatching { OgbonProtect.inspect("request") }.onSuccess { snap ->
            inspection = snap
            statusBanner = "Ready · SDK v${OgbonConfig.SDK_VERSION} · Engine: ${snap.envelope.engine}"
        }
    }

    fun runAction(action: String, user: OgbonUser? = null) {
        scope.launch {
            busy = true
            statusBanner = "Running check(\"$action\")..."
            try {
                val res = OgbonProtect.check(action = action, user = user)
                lastVerdict = res
                inspection = OgbonProtect.inspect(action = action, user = user)
                statusBanner = "check(\"$action\") -> ${res.verdict.uppercase()} (risk ${res.risk}/100 · ${res.elapsedMs} ms · live=${res.live})"
            } catch (t: Throwable) {
                statusBanner = "Error: ${t.message}"
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "OGBON · ANDROID AGENT PROTECTION",
            color = OgbMuted,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.2.sp,
        )
        Text(
            text = "SDK Live Inspector",
            color = OgbText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = statusBanner,
            color = OgbBlue,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
        )

        SectionCard(title = "KEY CONFIGURATION") {
            OutlinedTextField(
                value = publicKey,
                onValueChange = { publicKey = it },
                label = { Text("Ogbon Public Key (ogb_pub_...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    onApplyPublicKey(publicKey.trim())
                    statusBanner = "Re-initialized SDK with ${publicKey.trim().take(18)}..."
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text("Apply Public Key", color = OgbText)
            }
        }

        SectionCard(title = "LIVE API CHECKS & HARDWARE INTENT PROOFS") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionButton("check(\"request\")", enabled = !busy) { runAction("request") }
                ActionButton("signup (gmail.com)", enabled = !busy) {
                    runAction("signup", OgbonUser(emailDomain = "gmail.com"))
                }
                ActionButton("signup (throwaway)", enabled = !busy) {
                    runAction("signup", OgbonUser(emailDomain = "mailinator.com"))
                }
                ActionButton("transfer (Biometric UV)", enabled = !busy) {
                    scope.launch {
                        busy = true
                        statusBanner = "Running checkWithIntentProof(\"transfer\")..."
                        try {
                            val res = onProveTransfer()
                            lastVerdict = res
                            statusBanner = "transfer -> ${res.verdict.uppercase()} · provenance=${res.provenance ?: "-"} · uv=${res.uvVerified}"
                        } catch (t: Throwable) {
                            statusBanner = "Intent proof error: ${t.message}"
                        } finally {
                            busy = false
                        }
                    }
                }
            }
        }

        lastVerdict?.let { v ->
            val tone = when {
                v.isBlocked -> OgbBad
                v.isChallenged -> OgbWarn
                else -> OgbGood
            }
            SectionCard(title = "LATEST VERDICT") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = v.verdict.uppercase(),
                        color = tone,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = "RISK ${v.risk}/100 · ${v.who}",
                        color = OgbText,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
                Spacer(Modifier.height(6.dp))
                MonoRow("Token", v.token.ifBlank { "(offline fallback)" }.take(28))
                MonoRow("Provenance", v.provenance ?: "-")
                MonoRow("Hardware UV", "${v.uvVerified} (${v.hardwareKeyId ?: "none"})")
                MonoRow("Email Domain", v.emailDomain?.let { "${it.domain} (${it.classification})" } ?: "-")
                MonoRow("Session ID", v.sessionId ?: "-")
                MonoRow("Device ID", v.deviceId ?: "-")
                MonoRow("Trust Tier", v.trustTier)
                MonoRow("Envelope Verified", v.envelopeVerified.toString())
                MonoRow("Rule", v.rule?.name ?: "Risk engine")
                v.errorMessage?.let { MonoRow("Error", it) }
            }
        }

        inspection?.let { snap ->
            SectionCard(title = "LOCAL SIGNALS & OGB4 X25519 ENVELOPE") {
                MonoRow("Device", "${snap.hardware.displayName} (${snap.hardware.osVersion})")
                MonoRow("Package", snap.hardware.packageName)
                MonoRow("Fingerprint", snap.fingerprint.take(24) + "…")
                MonoRow("SimHash", snap.simhash)
                MonoRow("Envelope Engine", "${snap.envelope.engine} (${snap.envelope.build})")
                MonoRow("Keystore HW / StrongBox", "${snap.playIntegrity?.keystoreHardwareBacked} / ${snap.playIntegrity?.keystoreStrongBox}")
                MonoRow("Rooted / Emulator", "${snap.evaluation.integrity.rooted} / ${snap.evaluation.integrity.emulator}")
                MonoRow("Hooking / Cloned", "${snap.evaluation.integrity.hooking} / ${snap.evaluation.integrity.cloned}")
            }
        }

        SectionCard(title = "UI ENFORCEMENT PREVIEWS") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        onPreviewChallenge(
                            OgbonVerdict(
                                verdict = "challenge",
                                token = "otk_preview_challenge",
                                risk = 58,
                                who = "person",
                                live = true,
                                rule = OgbonRuleMatch("rul_preview", "Step-up verification"),
                            )
                        )
                    },
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text("Preview Challenge", color = OgbText)
                }
                OutlinedButton(
                    onClick = {
                        OgbonProtect.showQuarantine(
                            OgbonVerdict(
                                verdict = "block",
                                token = "otk_preview_block",
                                risk = 96,
                                who = "bot",
                                live = true,
                                sessionId = "ses_preview_01",
                                deviceId = "dev_preview_01",
                                rule = OgbonRuleMatch("rul_preview_block", "Block hooked/rooted devices"),
                                signals = listOf(OgbonSignal("hooking", "Frida hooking", "Runtime instrumentation detected", "high")),
                            )
                        )
                    },
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text("Preview Quarantine", color = OgbBad)
                }
            }
        }

        Spacer(Modifier.height(64.dp))
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = OgbSurface),
        border = BorderStroke(1.dp, OgbBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                color = OgbMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ActionButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = OgbText, contentColor = OgbBg),
    ) {
        Text(text = label, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
    }
}

@Composable
private fun MonoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = OgbMuted, fontSize = 12.sp)
        Text(text = value, color = OgbText, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
}
