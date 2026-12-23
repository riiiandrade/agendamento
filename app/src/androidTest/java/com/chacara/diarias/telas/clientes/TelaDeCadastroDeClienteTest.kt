package com.chacara.diarias.telas.clientes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.clientes.EstadoDoCadastroDeCliente
import com.chacara.diarias.telas.tema.AgendamentoTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDeCadastroDeClienteTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeCamposErroEAcionaSalvarECancelar() {
        var salvou = false
        var cancelou = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(
                        nome = "Roberto Costa",
                        telefone = "(11) 98765-4321",
                        mensagemDeErro = "Telefone inválido.",
                    ),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = { salvou = true },
                    aoCancelar = { cancelou = true },
                )
            }
        }

        regraCompose.onNodeWithText("Roberto Costa").assertIsDisplayed()
        regraCompose.onNodeWithText("Telefone inválido.").assertIsDisplayed()
        regraCompose.onNodeWithText("Salvar").performClick()
        assertTrue(salvou)

        regraCompose.onNodeWithText("Cancelar").performClick()
        assertTrue(cancelou)
    }
}
