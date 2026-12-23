package com.chacara.diarias.telas.calendario

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.calendario.EstadoDoCalendario
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.telas.tema.AgendamentoTheme
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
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
}
