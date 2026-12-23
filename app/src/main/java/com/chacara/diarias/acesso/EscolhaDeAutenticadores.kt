package com.chacara.diarias.acesso

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL

/** Escolhe os autenticadores aceitos conforme a versão do Android. */
class EscolhaDeAutenticadores {
    fun para(nivelDaApi: Int): Int {
        if (nivelDaApi >= PRIMEIRA_API_COM_BIOMETRIA_FORTE_E_CREDENCIAL) return BIOMETRIC_STRONG or DEVICE_CREDENTIAL
        return BIOMETRIC_WEAK or DEVICE_CREDENTIAL
    }

    private companion object {
        const val PRIMEIRA_API_COM_BIOMETRIA_FORTE_E_CREDENCIAL = 30
    }
}
