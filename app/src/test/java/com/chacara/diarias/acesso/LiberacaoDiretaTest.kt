package com.chacara.diarias.acesso

import androidx.biometric.BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED
import androidx.biometric.BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE
import androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiberacaoDiretaTest {
    private val liberacao = LiberacaoDireta()

    @Test
    fun naoLiberaQuandoOAparelhoPodeAutenticar() {
        assertFalse(liberacao.deveLiberar(BIOMETRIC_SUCCESS))
    }

    @Test
    fun liberaQuandoNaoHaBloqueioConfigurado() {
        assertTrue(liberacao.deveLiberar(BIOMETRIC_ERROR_NONE_ENROLLED))
        assertTrue(liberacao.deveLiberar(BIOMETRIC_ERROR_NO_HARDWARE))
    }
}
