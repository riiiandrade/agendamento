package com.chacara.diarias.telas.clientes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.clientes.EstadoDaListaDeClientes
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.telas.tema.AgendamentoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDeListaDeClientesTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeClientesEAcionaSelecaoENovoCliente() {
        var clienteSelecionado: Long? = null
        var novoClienteClicado = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeListaDeClientes(
                    estado = EstadoDaListaDeClientes(
                        clientes = listOf(
                            DadosDoCliente(3L, "Mariana Silva", "(11) 98765-4321", null),
                        ),
                    ),
                    aoAtualizarBusca = {},
                    aoSelecionarCliente = { clienteSelecionado = it },
                    aoNovoCliente = { novoClienteClicado = true },
                )
            }
        }

        regraCompose.onNodeWithText("Mariana Silva").assertIsDisplayed().performClick()
        assertEquals(3L, clienteSelecionado)

        regraCompose.onNodeWithText("Novo cliente").performClick()
        assertTrue(novoClienteClicado)
    }
}
