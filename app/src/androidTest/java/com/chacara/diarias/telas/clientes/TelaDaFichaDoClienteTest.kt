package com.chacara.diarias.telas.clientes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.clientes.EstadoDaFichaDoCliente
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.DadosDaReserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import com.chacara.diarias.telas.tema.AgendamentoTheme
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDaFichaDoClienteTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeFichaDoClienteESuasReservas() {
        var editou = false
        var reservaAberta: Long? = null

        val periodo = Periodo(LocalDateTime.of(2027, 1, 10, 14, 0), LocalDateTime.of(2027, 1, 12, 12, 0))
        regraCompose.setContent {
            AgendamentoTheme {
                TelaDaFichaDoCliente(
                    estado = EstadoDaFichaDoCliente(
                        cliente = DadosDoCliente(2L, "Pedro Santos", "(11) 98765-4321", null),
                        reservas = listOf(
                            DadosDaReserva(
                                id = 9L,
                                idDoCliente = 2L,
                                periodo = periodo,
                                valorTotal = Valor.deReais("600"),
                                valorRecebido = Valor.deReais("600"),
                                status = StatusDePagamento.PAGO,
                                saldo = Valor.ZERO,
                            ),
                        ),
                    ),
                    aoVoltar = {},
                    aoEditarCliente = { editou = true },
                    aoAbrirReserva = { reservaAberta = it },
                )
            }
        }

        regraCompose.onNodeWithText("Pedro Santos").assertIsDisplayed()
        regraCompose.onNodeWithText("Editar").performClick()
        assertTrue(editou)

        regraCompose.onNodeWithText("R$ 600,00").performClick()
        assertEquals(9L, reservaAberta)
    }
}
