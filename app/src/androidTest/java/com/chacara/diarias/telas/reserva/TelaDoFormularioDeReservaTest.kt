package com.chacara.diarias.telas.reserva

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.reserva.EstadoDoFormularioDeReserva
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDoFormularioDeReservaTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeClienteValoresErroEAcionaSalvar() {
        var salvou = false
        var cancelou = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoFormularioDeReserva(
                    estado = EstadoDoFormularioDeReserva(
                        clienteSelecionado = DadosDoCliente(1L, "Mariana Silva", "(11) 98765-4321", null),
                        dataEntrada = LocalDate.of(2027, 1, 23),
                        horaEntrada = LocalTime.of(14, 0),
                        dataSaida = LocalDate.of(2027, 1, 25),
                        horaSaida = LocalTime.of(12, 0),
                        valorTotalTexto = "450,00",
                        valorRecebidoTexto = "200,00",
                        mensagemDeErro = "O período conflita com outra reserva.",
                    ),
                    acoes = AcoesDoFormularioDeReserva(
                        aoAtualizarBuscaDeCliente = {},
                        aoSelecionarCliente = {},
                        aoCadastrarNovoCliente = {},
                        aoAtualizarEntrada = { _, _ -> },
                        aoAtualizarSaida = { _, _ -> },
                        aoAtualizarValorTotal = {},
                        aoRestaurarCalculoAutomatico = {},
                        aoAtualizarValorRecebido = {},
                        aoSalvar = { salvou = true },
                        aoCancelar = { cancelou = true },
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("Mariana Silva", substring = true).assertIsDisplayed()
        regraCompose.onNodeWithText("O período conflita com outra reserva.").assertIsDisplayed()
        regraCompose.onNodeWithText("Salvar reserva").performClick()
        assertTrue(salvou)

        regraCompose.onNodeWithText("Cancelar").performClick()
        assertTrue(cancelou)
    }

    @Test
    fun mantemCamposDeValorVisiveisEAcessiveisQuandoAlturaFicaReduzidaPeloTeclado() {
        var valorRecebidoAtualizado = ""

        regraCompose.setContent {
            AgendamentoTheme {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                ) {
                    TelaDoFormularioDeReserva(
                        estado = EstadoDoFormularioDeReserva(
                            clienteSelecionado = DadosDoCliente(1L, "Mariana Silva", "(11) 98765-4321", null),
                            dataEntrada = LocalDate.of(2027, 1, 23),
                            horaEntrada = LocalTime.of(14, 0),
                            dataSaida = LocalDate.of(2027, 1, 25),
                            horaSaida = LocalTime.of(12, 0),
                            valorTotalTexto = "450,00",
                            valorRecebidoTexto = "",
                        ),
                        acoes = AcoesDoFormularioDeReserva(
                            aoAtualizarBuscaDeCliente = {},
                            aoSelecionarCliente = {},
                            aoCadastrarNovoCliente = {},
                            aoAtualizarEntrada = { _, _ -> },
                            aoAtualizarSaida = { _, _ -> },
                            aoAtualizarValorTotal = {},
                            aoRestaurarCalculoAutomatico = {},
                            aoAtualizarValorRecebido = { valorRecebidoAtualizado = it },
                            aoSalvar = {},
                            aoCancelar = {},
                        ),
                    )
                }
            }
        }

        regraCompose.onNodeWithText("Valor total")
            .performScrollTo()
            .assertIsDisplayed()
        regraCompose.onNodeWithTag("campo_valor_recebido")
            .performScrollTo()
            .performClick()
            .assertIsDisplayed()
            .performTextReplacement("200,00")

        assertTrue(valorRecebidoAtualizado == "200,00")
    }

    @Test
    fun campoDeValorTotalContinuaVisivelComTecladoAberto() {
        var valorTotalAtualizado = ""

        regraCompose.setContent {
            AgendamentoTheme {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                ) {
                    TelaDoFormularioDeReserva(
                        estado = EstadoDoFormularioDeReserva(
                            clienteSelecionado = DadosDoCliente(1L, "Mariana Silva", "(11) 98765-4321", null),
                            dataEntrada = LocalDate.of(2027, 1, 23),
                            horaEntrada = LocalTime.of(14, 0),
                            dataSaida = LocalDate.of(2027, 1, 25),
                            horaSaida = LocalTime.of(12, 0),
                            valorTotalTexto = "450,00",
                            valorRecebidoTexto = "",
                        ),
                        acoes = AcoesDoFormularioDeReserva(
                            aoAtualizarBuscaDeCliente = {},
                            aoSelecionarCliente = {},
                            aoCadastrarNovoCliente = {},
                            aoAtualizarEntrada = { _, _ -> },
                            aoAtualizarSaida = { _, _ -> },
                            aoAtualizarValorTotal = { valorTotalAtualizado = it },
                            aoRestaurarCalculoAutomatico = {},
                            aoAtualizarValorRecebido = {},
                            aoSalvar = {},
                            aoCancelar = {},
                        ),
                    )
                }
            }
        }

        regraCompose.onNodeWithTag("campo_valor_total")
            .performScrollTo()
            .performClick()
            .assertIsDisplayed()
            .performTextReplacement("500,00")

        assertTrue(valorTotalAtualizado == "500,00")
    }

    @Test
    fun barraSuperiorEAreaDeBotoesUsamFundoDoAppNosTemasClaroEEscuro() {
        val estiloClaro = estiloDoFormularioDeReserva(PaletaClara)
        assertEquals(PaletaClara.fundoTela, estiloClaro.fundoBarraSuperior)
        assertEquals(PaletaClara.fundoTela, estiloClaro.fundoAreaBotoes)
        assertEquals(PaletaClara.textoPrincipal, estiloClaro.conteudoBarraSuperior)

        val estiloEscuro = estiloDoFormularioDeReserva(PaletaEscura)
        assertEquals(PaletaEscura.fundoTela, estiloEscuro.fundoBarraSuperior)
        assertEquals(PaletaEscura.fundoTela, estiloEscuro.fundoAreaBotoes)
        assertEquals(PaletaEscura.textoPrincipal, estiloEscuro.conteudoBarraSuperior)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDoFormularioDeReserva(
                    estado = EstadoDoFormularioDeReserva(),
                    acoes = AcoesDoFormularioDeReserva(
                        aoAtualizarBuscaDeCliente = {},
                        aoSelecionarCliente = {},
                        aoCadastrarNovoCliente = {},
                        aoAtualizarEntrada = { _, _ -> },
                        aoAtualizarSaida = { _, _ -> },
                        aoAtualizarValorTotal = {},
                        aoRestaurarCalculoAutomatico = {},
                        aoAtualizarValorRecebido = {},
                        aoSalvar = {},
                        aoCancelar = {},
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("Nova reserva").assertIsDisplayed()
        regraCompose.onNodeWithText("Salvar reserva").assertIsDisplayed()
    }

    @Test
    fun seletorDeHoraAbreAoTocarNoCampoConfirmaECancela() {
        var horaEntradaAtualizada: LocalTime? = null
        var horaSaidaAtualizada: LocalTime? = null

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDoFormularioDeReserva(
                    estado = EstadoDoFormularioDeReserva(
                        dataEntrada = LocalDate.of(2027, 1, 23),
                        horaEntrada = LocalTime.of(14, 0),
                        dataSaida = LocalDate.of(2027, 1, 25),
                        horaSaida = LocalTime.of(12, 0),
                    ),
                    acoes = AcoesDoFormularioDeReserva(
                        aoAtualizarBuscaDeCliente = {},
                        aoSelecionarCliente = {},
                        aoCadastrarNovoCliente = {},
                        aoAtualizarEntrada = { _, hora -> horaEntradaAtualizada = hora },
                        aoAtualizarSaida = { _, hora -> horaSaidaAtualizada = hora },
                        aoAtualizarValorTotal = {},
                        aoRestaurarCalculoAutomatico = {},
                        aoAtualizarValorRecebido = {},
                        aoSalvar = {},
                        aoCancelar = {},
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("14:00").performClick()
        regraCompose.onNodeWithTag("dialogo_seletor_hora").assertIsDisplayed()
        regraCompose.onAllNodesWithText("Cancelar")[0].performClick()
        regraCompose.onNodeWithTag("dialogo_seletor_hora").assertDoesNotExist()
        assertEquals(null, horaEntradaAtualizada)
        regraCompose.onNodeWithText("14:00").assertIsDisplayed()

        regraCompose.onNodeWithText("12:00").performClick()
        regraCompose.onNodeWithTag("dialogo_seletor_hora").assertIsDisplayed()
        regraCompose.onNodeWithText("Confirmar").performClick()
        regraCompose.onNodeWithTag("dialogo_seletor_hora").assertDoesNotExist()
        assertEquals(LocalTime.of(12, 0), horaSaidaAtualizada)
    }

    @Test
    fun rotuloValorTotalEValorRecebidoFicamAcimaDaCaixaSemCortarBorda() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDoFormularioDeReserva(
                    estado = EstadoDoFormularioDeReserva(
                        valorTotalTexto = "0,00",
                        valorCalculadoAutomaticamente = true,
                        valorRecebidoTexto = "",
                    ),
                    acoes = AcoesDoFormularioDeReserva(
                        aoAtualizarBuscaDeCliente = {},
                        aoSelecionarCliente = {},
                        aoCadastrarNovoCliente = {},
                        aoAtualizarEntrada = { _, _ -> },
                        aoAtualizarSaida = { _, _ -> },
                        aoAtualizarValorTotal = {},
                        aoRestaurarCalculoAutomatico = {},
                        aoAtualizarValorRecebido = {},
                        aoSalvar = {},
                        aoCancelar = {},
                    ),
                )
            }
        }

        val rotuloTotal = regraCompose.onNodeWithText("Valor total")
            .performScrollTo()
            .getUnclippedBoundsInRoot()
        val campoTotal = regraCompose.onNodeWithTag("campo_valor_total")
            .performScrollTo()
            .getUnclippedBoundsInRoot()
        val indicadorAutomatico = regraCompose.onNodeWithText("Calculado automaticamente")
            .performScrollTo()
            .getUnclippedBoundsInRoot()
        assertTrue(rotuloTotal.bottom <= campoTotal.top)
        assertTrue(campoTotal.bottom <= indicadorAutomatico.top)

        val rotuloRecebido = regraCompose.onNodeWithText("Valor recebido (opcional)")
            .performScrollTo()
            .getUnclippedBoundsInRoot()
        val campoRecebido = regraCompose.onNodeWithTag("campo_valor_recebido")
            .performScrollTo()
            .getUnclippedBoundsInRoot()
        assertTrue(rotuloRecebido.bottom <= campoRecebido.top)
    }
}
