package dev.aslamhossin.samples.biometriccompose

import androidx.biometric.AuthenticationRequest
import androidx.biometric.AuthenticationResult
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthPolicyTest {

    @Test
    fun evaluatesAllBiometricManagerReadinessStates() {
        assertEquals(
            HardwareReadiness.Ready,
            AuthPolicy.evaluateReadiness(BiometricManager.BIOMETRIC_SUCCESS),
        )
        assertEquals(
            HardwareReadiness.NeedsEnrollment,
            AuthPolicy.evaluateReadiness(BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED),
        )
        val noHardware = AuthPolicy.evaluateReadiness(BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE)
        assertTrue(noHardware is HardwareReadiness.Unavailable)
        assertEquals(
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            (noHardware as HardwareReadiness.Unavailable).code,
        )
        assertTrue(
            AuthPolicy.evaluateReadiness(BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE)
                is HardwareReadiness.Unavailable,
        )
        assertTrue(
            AuthPolicy.evaluateReadiness(BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED)
                is HardwareReadiness.Unavailable,
        )
    }

    @Test
    fun mapsAuthenticatorBitmasksByMode() {
        assertEquals(
            BiometricManager.Authenticators.BIOMETRIC_STRONG,
            AuthPolicy.authenticatorsFor(AuthMode.STRONG_ONLY),
        )
        assertEquals(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            AuthPolicy.authenticatorsFor(AuthMode.WEAK_OR_CREDENTIAL),
        )
    }

    @Test
    fun buildsDistinctAuthenticationRequestsForStrongAndCredentialModes() {
        val strong = AuthPolicy.buildRequest(AuthMode.STRONG_ONLY)
        assertTrue(strong.minStrength is AuthenticationRequest.Biometric.Strength.Class3)
        assertEquals(1, strong.authFallbacks.size)
        assertTrue(strong.isConfirmationRequired)

        val cred = AuthPolicy.buildRequest(AuthMode.WEAK_OR_CREDENTIAL)
        assertEquals(AuthenticationRequest.Biometric.Strength.Class2, cred.minStrength)
        assertEquals(
            listOf(AuthenticationRequest.Biometric.Fallback.DeviceCredential),
            cred.authFallbacks,
        )
    }

    @Test
    fun mapsSuccessCustomFallbackCancelAndErrors() {
        val success = AuthPolicy.mapResult(
            AuthenticationResult.Success(
                crypto = null,
                authType = BiometricPrompt.AUTHENTICATION_RESULT_TYPE_BIOMETRIC,
            ),
        )
        assertEquals(AuthOutcome.Verified("Biometric Sensor"), success)

        val customFallback = AuthPolicy.mapResult(
            AuthenticationResult.CustomFallbackSelected(
                AuthenticationRequest.Biometric.Fallback.CustomOption("Use App Recovery PIN"),
            ),
        )
        assertEquals(AuthOutcome.CustomFallback("Use App Recovery PIN"), customFallback)

        val canceled = AuthPolicy.mapResult(
            AuthenticationResult.Error(BiometricPrompt.ERROR_USER_CANCELED, "User canceled"),
        )
        assertEquals(AuthOutcome.Canceled("User canceled"), canceled)

        val lockout = AuthPolicy.mapResult(
            AuthenticationResult.Error(BiometricPrompt.ERROR_LOCKOUT, "Too many attempts"),
        )
        assertEquals(AuthOutcome.Failed(BiometricPrompt.ERROR_LOCKOUT, "Too many attempts"), lockout)
    }
}
