package com.chacara.diarias.regras.bloqueio

import com.chacara.diarias.regras.valores.Periodo
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DatasBloqueadasTest {
    private val bloqueadas = DatasBloqueadas(
        listOf(DataBloqueada(LocalDate.of(2026, 1, 24), "Manutenção")),
    )

    private fun periodo(entrada: String, saida: String) =
        Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida))

    @Test
    fun contemADataBloqueada() {
        assertTrue(bloqueadas.contem(LocalDate.of(2026, 1, 24)))
        assertFalse(bloqueadas.contem(LocalDate.of(2026, 1, 25)))
    }

    @Test
    fun bloqueiaPeriodoQueOcupaODiaBloqueado() {
        assertTrue(bloqueadas.bloqueia(periodo("2026-01-23T14:00", "2026-01-24T12:00")))
    }

    @Test
    fun naoBloqueiaPeriodoQueTerminaNaMeiaNoiteDoDiaBloqueado() {
        assertFalse(bloqueadas.bloqueia(periodo("2026-01-23T14:00", "2026-01-24T00:00")))
    }

    @Test
    fun naoBloqueiaPeriodoEmOutrosDias() {
        assertFalse(bloqueadas.bloqueia(periodo("2026-01-25T14:00", "2026-01-26T12:00")))
    }

    @Test
    fun dataBloqueadaExpoeDadosParaExibicao() {
        val dados = bloqueadas.paraExibicao().single()
        assertEquals(LocalDate.of(2026, 1, 24), dados.data)
        assertEquals("Manutenção", dados.motivo)
    }
}
