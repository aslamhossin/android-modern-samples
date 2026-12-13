package dev.aslamhossin.samples.biometriccompose

import androidx.biometric.BiometricManager
import androidx.biometric.compose.rememberAuthenticationLauncher
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun BiometricSampleScreen() {
    val context = LocalContext.current
    val biometricManager = remember(context) { BiometricManager.from(context) }

    var mode by remember { mutableStateOf(AuthMode.WEAK_OR_CREDENTIAL) }
    var outcome by remember { mutableStateOf<AuthOutcome>(AuthOutcome.Idle) }
    var failedAttempts by remember { mutableIntStateOf(0) }

    val readiness = remember(biometricManager, mode) {
        AuthPolicy.evaluateReadiness(
            biometricManager.canAuthenticate(AuthPolicy.authenticatorsFor(mode)),
        )
    }

    val authLauncher = rememberAuthenticationLauncher { result ->
        outcome = AuthPolicy.mapResult(result)
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "androidx.biometric:biometric-compose 1.4.0",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "ComponentActivity + rememberAuthenticationLauncher without FragmentActivity boilerplate.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == AuthMode.WEAK_OR_CREDENTIAL,
                    onClick = { mode = AuthMode.WEAK_OR_CREDENTIAL },
                    label = { Text("Weak + Credential") },
                )
                FilterChip(
                    selected = mode == AuthMode.STRONG_ONLY,
                    onClick = { mode = AuthMode.STRONG_ONLY },
                    label = { Text("Strong + Custom PIN") },
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (readiness) {
                            HardwareReadiness.Ready -> "Hardware Status: Ready"
                            HardwareReadiness.NeedsEnrollment -> "Hardware Status: Needs Biometric Enrollment"
                            is HardwareReadiness.Unavailable -> "Hardware Status: ${readiness.reason}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = when (val current = outcome) {
                            AuthOutcome.Idle -> "Result: Waiting to launch prompt."
                            is AuthOutcome.Verified -> "Result: Authenticated via ${current.authTypeLabel}"
                            is AuthOutcome.CustomFallback -> "Result: Custom fallback chosen (${current.optionText})"
                            is AuthOutcome.Canceled -> "Result: Canceled (${current.detail})"
                            is AuthOutcome.Failed -> "Result: Error ${current.errorCode} — ${current.message}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (failedAttempts > 0) {
                        Text(
                            text = "Transient failed attempts: $failedAttempts",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        failedAttempts = 0
                        authLauncher.launch(AuthPolicy.buildRequest(mode))
                    },
                    enabled = readiness is HardwareReadiness.Ready,
                ) {
                    Text("Launch Auth")
                }
                OutlinedButton(
                    onClick = { authLauncher.cancel() },
                ) {
                    Text("Cancel")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
