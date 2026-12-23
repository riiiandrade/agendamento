package com.chacara.diarias.telas.acesso

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.acesso.EstadoDeAcesso
import com.chacara.diarias.estado.acesso.SituacaoDeAcesso
import com.chacara.diarias.telas.tema.AgendamentoTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDeBloqueioDeAcessoTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeMensagemDeBloqueioEAcionaTentarNovamente() {
        var tentouNovamente = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeBloqueioDeAcesso(
                    estado = EstadoDeAcesso(
                        situacao = SituacaoDeAcesso.BLOQUEADO,
                        falhouAutenticacao = true,
                    ),
                    aoTentarNovamente = { tentouNovamente = true },
                )
            }
        }

        regraCompose.onNodeWithText("Acesso protegido").assertIsDisplayed()
        regraCompose.onNodeWithText("Tentar novamente").performClick()
        assertTrue(tentouNovamente)
    }
}
