package dev.aslamhossin.samples.biometriccompose

import androidx.biometric.AuthenticationRequest
import androidx.biometric.AuthenticationRequest.Biometric.Fallback
import androidx.biometric.AuthenticationRequest.Biometric.Strength
import androidx.biometric.AuthenticationRequest.BodyContent
import androidx.biometric.AuthenticationResult
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt

/** Authentication tier selectable in the sample UI. */
enum class AuthMode {
    /** Class 3 (Strong) biometric hardware with a custom PIN/password fallback action. */
    STRONG_ONLY,

    /** Class 2 (Weak) biometric hardware or system device PIN/pattern/password fallback. */
    WEAK_OR_CREDENTIAL,
}

/** Normalized hardware/enrollment readiness derived from [BiometricManager.canAuthenticate]. */
sealed interface HardwareReadiness {
    data object Ready : HardwareReadiness
    data object NeedsEnrollment : HardwareReadiness
    data class Unavailable(val reason: String, val code: Int) : HardwareReadiness
}

/** Immutable UI outcome rendered after `rememberAuthenticationLauncher` returns. */
sealed interface AuthOutcome {
    data object Idle : AuthOutcome
    data class Verified(val authTypeLabel: String) : AuthOutcome
    data class CustomFallback(val optionText: String) : AuthOutcome
    data class Canceled(val detail: String) : AuthOutcome
    data class Failed(val errorCode: Int, val message: String) : AuthOutcome
}

/**
 * Pure Kotlin policy mapping [BiometricManager] flags and [AuthenticationResult]
 * values to deterministic UI states without requiring instrumentation mocks.
 */
object AuthPolicy {

    fun authenticatorsFor(mode: AuthMode): Int = when (mode) {
        AuthMode.STRONG_ONLY -> BiometricManager.Authenticators.BIOMETRIC_STRONG
        AuthMode.WEAK_OR_CREDENTIAL ->
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
    }

    fun evaluateReadiness(canAuthenticateResult: Int): HardwareReadiness = when (canAuthenticateResult) {
        BiometricManager.BIOMETRIC_SUCCESS -> HardwareReadiness.Ready
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> HardwareReadiness.NeedsEnrollment
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
            HardwareReadiness.Unavailable("No biometric sensor detected on this device.", canAuthenticateResult)
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
            HardwareReadiness.Unavailable("Biometric sensor is currently unavailable.", canAuthenticateResult)
        BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED ->
            HardwareReadiness.Unavailable("A system security update is required before biometrics can run.", canAuthenticateResult)
        else ->
            HardwareReadiness.Unavailable("Biometric authentication cannot start (code $canAuthenticateResult).", canAuthenticateResult)
    }

    fun buildRequest(mode: AuthMode): AuthenticationRequest.Biometric = when (mode) {
        AuthMode.STRONG_ONLY -> AuthenticationRequest.biometricRequest(
            title = "Approve High-Risk Action",
            Fallback.CustomOption(
                text = "Use App Recovery PIN",
                iconType = Fallback.ICON_TYPE_PASSWORD,
            ),
        ) {
            setSubtitle("Class 3 Strong Biometric")
            setContent(BodyContent.PlainText("Confirm transfer using hardware-backed biometrics."))
            setMinStrength(Strength.Class3())
            setIsConfirmationRequired(true)
        }

        AuthMode.WEAK_OR_CREDENTIAL -> AuthenticationRequest.biometricRequest(
            title = "Unlock Vault",
            Fallback.DeviceCredential,
        ) {
            setSubtitle("Biometric or Device PIN / Pattern")
            setContent(BodyContent.PlainText("Verify identity with biometrics or your screen lock."))
            setMinStrength(Strength.Class2)
            setIsConfirmationRequired(false)
        }
    }

    fun mapResult(result: AuthenticationResult): AuthOutcome = when (result) {
        is AuthenticationResult.Success -> {
            val label = when (result.authType) {
                BiometricPrompt.AUTHENTICATION_RESULT_TYPE_BIOMETRIC -> "Biometric Sensor"
                BiometricPrompt.AUTHENTICATION_RESULT_TYPE_DEVICE_CREDENTIAL -> "Device Credential"
                else -> "Verified (${result.authType})"
            }
            AuthOutcome.Verified(label)
        }

        is AuthenticationResult.CustomFallbackSelected ->
            AuthOutcome.CustomFallback(result.fallback.text)

        is AuthenticationResult.Error -> {
            if (result.errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                result.errorCode == BiometricPrompt.ERROR_CANCELED ||
                result.errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON
            ) {
                AuthOutcome.Canceled(result.errString.toString())
            } else {
                AuthOutcome.Failed(result.errorCode, result.errString.toString())
            }
        }
    }
}
