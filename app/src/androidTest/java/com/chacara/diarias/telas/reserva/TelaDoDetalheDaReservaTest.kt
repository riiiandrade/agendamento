package com.chacara.diarias.telas.reserva

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.reserva.EstadoDoDetalheDaReserva
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.DadosDaReserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import com.chacara.diarias.telas.tema.AgendamentoTheme
import java.time.LocalDateTime
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDoDetalheDaReservaTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeDadosDaReservaEAcionaBotoes() {
        var editou = false
        var excluiu = false
        var abriuPagamento = false

        val periodo = Periodo(LocalDateTime.of(2027, 1, 23, 14, 0), LocalDateTime.of(2027, 1, 25, 12, 0))
        val reserva = DadosDaReserva(
            id = 1L,
            idDoCliente = 1L,
            periodo = periodo,
            valorTotal = Valor.deReais("450"),
            valorRecebido = Valor.deReais("200"),
            status = StatusDePagamento.PENDENTE,
            saldo = Valor.deReais("250"),
        )
        val cliente = DadosDoCliente(1L, "Mariana Silva", "(11) 98765-4321", "123.456.789-00")

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoDetalheDaReserva(
                    estado = EstadoDoDetalheDaReserva(reserva = reserva, cliente = cliente),
                    acoes = AcoesDoDetalheDaReserva(
                        aoVoltar = {},
                        aoEditar = { editou = true },
                        aoExcluir = { excluiu = true },
                        aoAbrirPagamento = { abriuPagamento = true },
                        aoFecharPagamento = {},
                        aoAtualizarValorPagamento = {},
                        aoConfirmarPagamento = {},
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("Mariana Silva").assertIsDisplayed()
        regraCompose.onNodeWithText("Pendente").assertIsDisplayed()
        regraCompose.onNodeWithText("Registrar pagamento").performClick()
        assertTrue(abriuPagamento)

        regraCompose.onNodeWithText("Editar").performClick()
        assertTrue(editou)

        regraCompose.onNodeWithText("Excluir").performClick()
        assertTrue(excluiu)
    }

    @Test
    fun exibeBotaoWhatsAppDesabilitadoSemTelefoneEMostraErroQuandoNaoAbre() {
        var clicouWhatsApp = false
        val periodo = Periodo(LocalDateTime.of(2027, 1, 23, 14, 0), LocalDateTime.of(2027, 1, 25, 12, 0))
        val reserva = DadosDaReserva(
            id = 1L,
            idDoCliente = 1L,
            periodo = periodo,
            valorTotal = Valor.deReais("450"),
            valorRecebido = Valor.deReais("200"),
            status = StatusDePagamento.PENDENTE,
            saldo = Valor.deReais("250"),
        )
        val clienteSemTelefone = DadosDoCliente(1L, "Mariana Silva", "", null)

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoDetalheDaReserva(
                    estado = EstadoDoDetalheDaReserva(
                        reserva = reserva,
                        cliente = clienteSemTelefone,
                        erroWhatsApp = "Não foi possível abrir o WhatsApp.",
                    ),
                    acoes = AcoesDoDetalheDaReserva(
                        aoVoltar = {},
                        aoEditar = {},
                        aoExcluir = {},
                        aoAbrirPagamento = {},
                        aoFecharPagamento = {},
                        aoAtualizarValorPagamento = {},
                        aoConfirmarPagamento = {},
                        aoEnviarWhatsApp = { clicouWhatsApp = true },
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("Enviar mensagem no WhatsApp").assertIsNotEnabled()
        regraCompose.onNodeWithText("Cliente sem telefone cadastrado").assertIsDisplayed()
        regraCompose.onNodeWithText("Não foi possível abrir o WhatsApp.").assertIsDisplayed()
        assertTrue(!clicouWhatsApp)
    }
}
