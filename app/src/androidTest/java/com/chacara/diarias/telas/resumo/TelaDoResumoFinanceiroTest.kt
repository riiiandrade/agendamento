package com.chacara.diarias.telas.resumo

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.resumo.EstadoDoResumoFinanceiro
import com.chacara.diarias.estado.resumo.ItemDeReservaDoResumo
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.resumo.ResumoDoMes
import com.chacara.diarias.regras.valores.Valor
import com.chacara.diarias.telas.tema.AgendamentoTheme
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TelaDoResumoFinanceiroTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeTotaisEReservasDoMes() {
        var reservaAberta: Long? = null

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoResumoFinanceiro(
                    estado = EstadoDoResumoFinanceiro(
                        mesAtual = YearMonth.of(2027, 1),
                        resumo = ResumoDoMes(
                            totalRecebido = Valor.deReais("4250"),
                            saldoAReceber = Valor.deReais("1150"),
                            diasAlugados = 18,
                            reservasSemInformacao = 0,
                        ),
                        reservasDoMes = listOf(
                            ItemDeReservaDoResumo(
                                id = 7L,
                                nomeDoCliente = "Carlos Andrade",
                                valorTotal = Valor.deReais("350"),
                                status = StatusDePagamento.PAGO,
                                periodoTexto = "10/01 - 12/01",
                            ),
                        ),
                    ),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoAbrirReserva = { reservaAberta = it },
                )
            }
        }

        regraCompose.onNodeWithText("Janeiro 2027").assertIsDisplayed()
        regraCompose.onNodeWithText("R$ 4250,00").assertIsDisplayed()
        regraCompose.onNodeWithText("R$ 1150,00").assertIsDisplayed()
        regraCompose.onNodeWithText("18 dias").assertIsDisplayed()
        regraCompose.onNodeWithText("Carlos Andrade").performClick()
        assertEquals(7L, reservaAberta)
    }

    @Test
    fun exibeBotaoGerarRelatorioDoMesEAcionaAcao() {
        var gerouRelatorio = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoResumoFinanceiro(
                    estado = EstadoDoResumoFinanceiro(
                        mesAtual = YearMonth.of(2027, 1),
                        erroRelatorio = "Não foi possível gerar o relatório em PDF.",
                    ),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoAbrirReserva = {},
                    aoGerarRelatorio = { gerouRelatorio = true },
                )
            }
        }

        regraCompose.onNodeWithText("Não foi possível gerar o relatório em PDF.").assertIsDisplayed()
        regraCompose.onNodeWithText("Gerar relatório do mês").assertIsDisplayed().performClick()
        org.junit.Assert.assertTrue(gerouRelatorio)
    }
}
