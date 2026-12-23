package com.chacara.diarias.acesso

import androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS

/** Decide se o acesso é liberado sem pedir nada (aparelho sem bloqueio configurado). */
class LiberacaoDireta {
    fun deveLiberar(resultadoDeCanAuthenticate: Int): Boolean =
        resultadoDeCanAuthenticate != BIOMETRIC_SUCCESS
}
