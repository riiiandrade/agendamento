package com.chacara.diarias.acesso

import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Regressão: o app fechava ao abrir no Samsung S24+ com
 * "IllegalArgumentException: Can only use lower 16 bits for requestCode".
 * A MainActivity é FragmentActivity (exigência do BiometricPrompt) e o biometric 1.1.0
 * trazia o androidx.fragment 1.2.5, que recusa os requestCodes do ActivityResultRegistry
 * usados para pedir a permissão de notificação.
 */
class PedidoDePermissaoNaAtividadeDoAutenticadorTest {

    @Test
    fun pedirPermissaoDeNotificacaoPeloRegistroDeResultadosNaoDerrubaAAtividade() {
        ActivityScenario.launch(AtividadeDeTesteDoAutenticador::class.java).use { cenario ->
            var falha: Throwable? = null
            cenario.onActivity { atividade ->
                falha = runCatching { pedirPermissaoDeNotificacao(atividade) }.exceptionOrNull()
            }
            assertNull("O pedido de permissão derrubou a atividade: $falha", falha)
        }
    }

    private fun pedirPermissaoDeNotificacao(atividade: AtividadeDeTesteDoAutenticador) {
        val pedido = atividade.activityResultRegistry.register(
            CHAVE_DO_PEDIDO,
            ActivityResultContracts.RequestPermission(),
        ) { }
        pedido.launch(Manifest.permission.POST_NOTIFICATIONS)
        pedido.unregister()
    }

    private companion object {
        const val CHAVE_DO_PEDIDO = "pedido_de_permissao_de_notificacao"
    }
}
