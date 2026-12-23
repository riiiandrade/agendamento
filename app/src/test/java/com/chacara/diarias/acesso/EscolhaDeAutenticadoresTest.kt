package com.chacara.diarias.acesso

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import org.junit.Assert.assertEquals
import org.junit.Test

class EscolhaDeAutenticadoresTest {
    private val escolha = EscolhaDeAutenticadores()

    @Test
    fun api30EPosterioresUsamBiometriaForteOuCredencial() {
        assertEquals(BIOMETRIC_STRONG or DEVICE_CREDENTIAL, escolha.para(30))
        assertEquals(BIOMETRIC_STRONG or DEVICE_CREDENTIAL, escolha.para(34))
    }

    @Test
    fun api26a29UsamBiometriaFracaOuCredencial() {
        assertEquals(BIOMETRIC_WEAK or DEVICE_CREDENTIAL, escolha.para(26))
        assertEquals(BIOMETRIC_WEAK or DEVICE_CREDENTIAL, escolha.para(29))
    }
}
