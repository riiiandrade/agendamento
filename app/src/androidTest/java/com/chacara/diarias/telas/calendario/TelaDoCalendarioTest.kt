package com.chacara.diarias.telas.calendario

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.calendario.EstadoDoCalendario
import com.chacara.diarias.estado.calendario.ItemDeReservaDoCalendario
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDoCalendarioTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeMesDiasEAcionaInteracoesPrincipais() {
        val janeiro = YearMonth.of(2027, 1)
        val dias = (1..31).associate { dia ->
            val data = janeiro.atDay(dia)
            val situacao = when (dia) {
                10 -> SituacaoDoDia.RESERVADO
                15 -> SituacaoDoDia.BLOQUEADO
                else -> SituacaoDoDia.LIVRE
            }
            data to situacao
        }
        var diaClicado: LocalDate? = null
        var avancoAcionado = false
        var novaReservaAcionada = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoCalendario(
                    estado = EstadoDoCalendario(mesAtual = janeiro, dias = dias),
                    aoVoltarMes = {},
                    aoAvancarMes = { avancoAcionado = true },
                    aoSelecionarDia = { diaClicado = it },
                    aoNovaReserva = { novaReservaAcionada = true },
                    aoBloquearDatas = {},
                )
            }
        }

        regraCompose.onNodeWithText("Janeiro 2027").assertIsDisplayed()
        regraCompose.onNodeWithText("10").performClick()
        assertEquals(LocalDate.of(2027, 1, 10), diaClicado)

        regraCompose.onNodeWithContentDescription("Próximo mês").performClick()
        assertTrue(avancoAcionado)

        regraCompose.onNodeWithText("Nova reserva").performClick()
        assertTrue(novaReservaAcionada)
    }

    @Test
    fun diaBloqueadoApareceVermelhoComCadeadoNaGradeENaLegendaEDiaDeHojeFicaDouradoSemPreencher() {
        val janeiro = YearMonth.of(2027, 1)
        val diaDeHoje = LocalDate.of(2027, 1, 12)
        val diaBloqueado = LocalDate.of(2027, 1, 15)
        val dias = (1..31).associate { dia ->
            val data = janeiro.atDay(dia)
            val situacao = when (data) {
                diaBloqueado -> SituacaoDoDia.BLOQUEADO
                else -> SituacaoDoDia.LIVRE
            }
            data to situacao
        }

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDoCalendario(
                    estado = EstadoDoCalendario(mesAtual = janeiro, dias = dias),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoSelecionarDia = {},
                    aoNovaReserva = {},
                    aoBloquearDatas = {},
                    dataDeHoje = diaDeHoje,
                )
            }
        }

        regraCompose.onNodeWithTag("dia_calendario_$diaBloqueado").assertIsDisplayed()
        regraCompose.onNodeWithTag("cadeado_dia_$diaBloqueado", useUnmergedTree = true).assertIsDisplayed()
        regraCompose.onNodeWithTag("legenda_bloqueado").assertIsDisplayed()
        regraCompose.onNodeWithTag("cadeado_legenda_bloqueado", useUnmergedTree = true).assertIsDisplayed()
        regraCompose.onNodeWithTag("dia_calendario_$diaDeHoje").assertIsDisplayed()

        val estiloBloqueadoClaro = estiloVisualDoDia(SituacaoDoDia.BLOQUEADO, false, false, PaletaClara)
        assertEquals(Color(0xFFD92D20), estiloBloqueadoClaro.corTexto)
        assertEquals(Color(0xFFFEE4E2), estiloBloqueadoClaro.corFundo)
        assertTrue(estiloBloqueadoClaro.exibirCadeado)

        val estiloBloqueadoEscuro = estiloVisualDoDia(SituacaoDoDia.BLOQUEADO, false, false, PaletaEscura)
        assertEquals(Color(0xFFF04438), estiloBloqueadoEscuro.corTexto)
        assertTrue(estiloBloqueadoEscuro.corFundo.red > estiloBloqueadoEscuro.corFundo.green)
        assertTrue(estiloBloqueadoEscuro.exibirCadeado)

        val legendaClara = estiloDaLegendaBloqueado(PaletaClara)
        assertEquals(Color(0xFFD92D20), legendaClara.corDoIcone)
        assertEquals(Color(0xFFFEE4E2), legendaClara.corFundo)
        assertTrue(legendaClara.exibirCadeado)

        val estiloHojeClaro = estiloVisualDoDia(SituacaoDoDia.LIVRE, false, true, PaletaClara)
        assertEquals(Color(0xFFF8C300), estiloHojeClaro.corDaBorda)
        assertNotEquals(Color(0xFFF8C300), estiloHojeClaro.corFundo)
        assertEquals(PaletaClara.livreFundo, estiloHojeClaro.corFundo)
    }

    @Test
    fun exibeListaDeReservasDoMesSemCaixaComNomeEPeriodo() {
        val dezembro = YearMonth.of(2026, 12)
        val reservas = listOf(
            ItemDeReservaDoCalendario(1L, "Mariana Silva", "24/12 a 25/12"),
            ItemDeReservaDoCalendario(2L, "Carlos Souza", "28/12 a 30/12"),
        )

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDoCalendario(
                    estado = EstadoDoCalendario(
                        mesAtual = dezembro,
                        reservasExibidas = reservas,
                    ),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoSelecionarDia = {},
                    aoNovaReserva = {},
                    aoBloquearDatas = {},
                )
            }
        }

        regraCompose.onNodeWithTag("lista_reservas_calendario").assertIsDisplayed()
        regraCompose.onNodeWithText("Reservas do mês").assertIsDisplayed()
        regraCompose.onNodeWithText("Mariana Silva").assertIsDisplayed()
        regraCompose.onNodeWithText("24/12 a 25/12").assertIsDisplayed()
        regraCompose.onNodeWithText("Carlos Souza").assertIsDisplayed()
        regraCompose.onNodeWithText("28/12 a 30/12").assertIsDisplayed()

        val estiloLista = estiloDaListaDeReservasDoCalendario()
        assertEquals(false, estiloLista.temCaixa)
        assertEquals(false, estiloLista.temFundo)
    }

    @Test
    fun exibeTituloDoDiaSelecionadoQuandoHaDiaSelecionado() {
        val dezembro = YearMonth.of(2026, 12)
        val dia = LocalDate.of(2026, 12, 24)
        val reservas = listOf(
            ItemDeReservaDoCalendario(1L, "Mariana Silva", "24/12 a 25/12"),
        )

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDoCalendario(
                    estado = EstadoDoCalendario(
                        mesAtual = dezembro,
                        diaSelecionado = dia,
                        reservasExibidas = reservas,
                    ),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoSelecionarDia = {},
                    aoNovaReserva = {},
                    aoBloquearDatas = {},
                )
            }
        }

        regraCompose.onNodeWithText("Reservas do dia 24/12").assertIsDisplayed()
        regraCompose.onNodeWithText("Mariana Silva").assertIsDisplayed()
        regraCompose.onNodeWithText("24/12 a 25/12").assertIsDisplayed()
    }

    @Test
    fun exibeMensagemVaziaQuandoMesNaoTemReservas() {
        val dezembro = YearMonth.of(2026, 12)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDoCalendario(
                    estado = EstadoDoCalendario(
                        mesAtual = dezembro,
                        reservasExibidas = emptyList(),
                    ),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoSelecionarDia = {},
                    aoNovaReserva = {},
                    aoBloquearDatas = {},
                )
            }
        }

        regraCompose.onNodeWithText("Reservas do mês").assertIsDisplayed()
        regraCompose.onNodeWithText("Nenhuma reserva neste mês").assertIsDisplayed()
    }
}
