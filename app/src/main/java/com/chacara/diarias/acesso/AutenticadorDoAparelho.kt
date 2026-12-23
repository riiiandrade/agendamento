package com.chacara.diarias.acesso

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.chacara.diarias.R

/** Pede biometria ou senha do aparelho; sem bloqueio configurado, libera direto. */
class AutenticadorDoAparelho(
    private val atividade: FragmentActivity,
    private val escolha: EscolhaDeAutenticadores = EscolhaDeAutenticadores(),
    private val liberacao: LiberacaoDireta = LiberacaoDireta(),
) {
    fun autenticar(aoLiberar: () -> Unit, aoFalhar: () -> Unit) {
        val autenticadores = escolha.para(Build.VERSION.SDK_INT)
        val resultado = BiometricManager.from(atividade).canAuthenticate(autenticadores)
        if (liberacao.deveLiberar(resultado)) return aoLiberar()
        val executor = ContextCompat.getMainExecutor(atividade)
        BiometricPrompt(atividade, executor, retorno(aoLiberar, aoFalhar)).authenticate(informacoes(autenticadores))
    }

    private fun informacoes(autenticadores: Int): BiometricPrompt.PromptInfo =
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(atividade.getString(R.string.acesso_titulo))
            .setSubtitle(atividade.getString(R.string.acesso_subtitulo))
            .setAllowedAuthenticators(autenticadores)
            .build()

    private fun retorno(aoLiberar: () -> Unit, aoFalhar: () -> Unit) =
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = aoLiberar()

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = aoFalhar()
        }
}
