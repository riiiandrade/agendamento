package com.chacara.diarias.telas.dia

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.dia.EstadoDoDetalheDoDia
import com.chacara.diarias.estado.dia.ItemDeReservaDoDia
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.telas.tema.AgendamentoTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDoDetalheDoDiaTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeReservasDoDiaEAcionaAcoes() {
        var reservaAberta: Long? = null
        var novaReservaClicada = false
        var bloquearClicado = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoDetalheDoDia(
                    estado = EstadoDoDetalheDoDia(
                        data = LocalDate.of(2027, 1, 23),
                        reservas = listOf(
                            ItemDeReservaDoDia(1L, "Carlos Andrade", "09:00", "14:00", StatusDePagamento.PAGO),
                        ),
                        bloqueado = false,
                    ),
                    aoVoltar = {},
                    aoAbrirReserva = { reservaAberta = it },
                    aoNovaReserva = { novaReservaClicada = true },
                    aoBloquearDia = { bloquearClicado = true },
                    aoDesbloquearDia = {},
                )
            }
        }

        regraCompose.onNodeWithText("Carlos Andrade").assertIsDisplayed().performClick()
        assertEquals(1L, reservaAberta)

        regraCompose.onNodeWithText("Pago").assertIsDisplayed()
        regraCompose.onNodeWithText("Nova reserva").performClick()
        assertTrue(novaReservaClicada)

        regraCompose.onNodeWithText("Bloquear dia").performClick()
        assertTrue(bloquearClicado)
    }

    @Test
    fun exibeAvisoEDesbloquearQuandoDiaBloqueado() {
        var desbloqueado = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDoDetalheDoDia(
                    estado = EstadoDoDetalheDoDia(
                        data = LocalDate.of(2027, 1, 15),
                        bloqueado = true,
                        motivoDoBloqueio = "Manutenção",
                    ),
                    aoVoltar = {},
                    aoAbrirReserva = {},
                    aoNovaReserva = {},
                    aoBloquearDia = {},
                    aoDesbloquearDia = { desbloqueado = true },
                )
            }
        }

        regraCompose.onNodeWithText("Manutenção", substring = true).assertIsDisplayed()
        regraCompose.onNodeWithText("Desbloquear").performClick()
        assertTrue(desbloqueado)
    }
}
