package com.chacara.diarias.telas.dia

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.chacara.diarias.estado.dia.EstadoDoDetalheDoDia
import com.chacara.diarias.estado.dia.ItemDeReservaDoDia
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.telas.tema.AgendamentoTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PainelAnimadoDoDiaTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun usaDeslizeVerticalDe250msERespeitaReducaoDeAnimacoes() {
        val normal = configuracaoDoPainelDoDia(reduzirAnimacoes = false)
        assertTrue(normal.animado)
        assertEquals(250, normal.duracaoEmMilissegundos)

        val reduzida = configuracaoDoPainelDoDia(reduzirAnimacoes = true)
        assertFalse(reduzida.animado)
        assertEquals(0, reduzida.duracaoEmMilissegundos)
    }

    @Test
    fun exibeEOcultaPainelDeReservasDoDiaComAnimatedVisibility() {
        var visivel by mutableStateOf(false)

        regraCompose.setContent {
            AgendamentoTheme {
                PainelAnimadoDoDia(
                    visivel = visivel,
                    reduzirAnimacoes = false,
                ) {
                    TelaDoDetalheDoDia(
                        estado = EstadoDoDetalheDoDia(
                            data = LocalDate.of(2027, 1, 23),
                            reservas = listOf(
                                ItemDeReservaDoDia(1L, "Carlos Andrade", "09:00", "14:00", StatusDePagamento.PAGO),
                            ),
                        ),
                        aoVoltar = { visivel = false },
                        aoAbrirReserva = {},
                        aoNovaReserva = {},
                        aoBloquearDia = {},
                        aoDesbloquearDia = {},
                    )
                }
            }
        }

        regraCompose.onNodeWithText("Carlos Andrade").assertDoesNotExist()

        regraCompose.runOnIdle { visivel = true }
        regraCompose.onNodeWithText("Carlos Andrade").assertIsDisplayed()

        regraCompose.runOnIdle { visivel = false }
        regraCompose.onNodeWithText("Carlos Andrade").assertDoesNotExist()
    }
}
