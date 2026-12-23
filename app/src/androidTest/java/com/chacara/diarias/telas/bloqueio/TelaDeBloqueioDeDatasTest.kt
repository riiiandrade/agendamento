package com.chacara.diarias.telas.bloqueio

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.bloqueio.EstadoDoBloqueioDeDatas
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.telas.tema.AgendamentoTheme
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDeBloqueioDeDatasTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun selecionaDataMotivoEConfirmaBloqueio() {
        val janeiro = YearMonth.of(2027, 1)
        val dias = (1..31).associate { janeiro.atDay(it) to SituacaoDoDia.LIVRE }
        var dataAlternada: LocalDate? = null
        var motivoAtualizado: String? = null
        var confirmou = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeBloqueioDeDatas(
                    estado = EstadoDoBloqueioDeDatas(
                        mesAtual = janeiro,
                        diasDoMes = dias,
                        datasSelecionadas = setOf(LocalDate.of(2027, 1, 15)),
                    ),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoAlternarData = { dataAlternada = it },
                    aoAtualizarMotivo = { motivoAtualizado = it },
                    aoConfirmar = { confirmou = true },
                    aoCancelar = {},
                )
            }
        }

        regraCompose.onNodeWithText("16").performClick()
        assertEquals(LocalDate.of(2027, 1, 16), dataAlternada)

        regraCompose.onNodeWithText("Manutenção").performClick()
        assertEquals("Manutenção", motivoAtualizado)

        regraCompose.onNodeWithText("Bloquear").assertIsDisplayed().performClick()
        assertTrue(confirmou)
    }
}
