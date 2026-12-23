package com.chacara.diarias.regras.valores

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PeriodoTest {
    private fun periodo(entrada: String, saida: String) =
        Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida))

    @Test(expected = IllegalArgumentException::class)
    fun saidaPrecisaSerDepoisDaEntrada() {
        periodo("2026-01-23T14:00", "2026-01-23T14:00")
    }

    @Test
    fun periodosSobrepostosConflitam() {
        val primeiro = periodo("2026-01-23T14:00", "2026-01-25T12:00")
        val segundo = periodo("2026-01-24T10:00", "2026-01-26T12:00")
        assertTrue(primeiro.sobrepoe(segundo))
        assertTrue(segundo.sobrepoe(primeiro))
    }

    @Test
    fun periodosEncostadosConflitam() {
        val primeiro = periodo("2026-01-23T14:00", "2026-01-25T12:00")
        val segundo = periodo("2026-01-25T12:00", "2026-01-26T12:00")
        assertTrue(primeiro.sobrepoe(segundo))
        assertTrue(segundo.sobrepoe(primeiro))
    }

    @Test
    fun periodosComUmMinutoDeIntervaloNaoConflitam() {
        val primeiro = periodo("2026-01-23T14:00", "2026-01-25T12:00")
        val segundo = periodo("2026-01-25T12:01", "2026-01-26T12:00")
        assertFalse(primeiro.sobrepoe(segundo))
        assertFalse(segundo.sobrepoe(primeiro))
    }

    @Test
    fun periodoContidoSobrepoe() {
        val grande = periodo("2026-01-20T14:00", "2026-01-30T12:00")
        val pequeno = periodo("2026-01-23T14:00", "2026-01-24T12:00")
        assertTrue(grande.sobrepoe(pequeno))
        assertTrue(pequeno.sobrepoe(grande))
    }

    @Test
    fun diasOcupadosIncluiDiaDaSaidaQuandoHaHorario() {
        val ocupados = periodo("2026-01-23T14:00", "2026-01-24T12:00").diasOcupados()
        assertEquals(listOf(LocalDate.of(2026, 1, 23), LocalDate.of(2026, 1, 24)), ocupados)
    }

    @Test
    fun diasOcupadosNaoIncluiDiaDaSaidaNaMeiaNoite() {
        val ocupados = periodo("2026-01-23T14:00", "2026-01-24T00:00").diasOcupados()
        assertEquals(listOf(LocalDate.of(2026, 1, 23)), ocupados)
    }

    @Test
    fun diariasCobradasContamPernoites() {
        val cobradas = periodo("2026-01-23T14:00", "2026-01-25T12:00").diariasCobradas()
        assertEquals(listOf(LocalDate.of(2026, 1, 23), LocalDate.of(2026, 1, 24)), cobradas)
    }

    @Test
    fun mesmoDiaCobraUmaDiaria() {
        val cobradas = periodo("2026-01-23T09:00", "2026-01-23T18:00").diariasCobradas()
        assertEquals(listOf(LocalDate.of(2026, 1, 23)), cobradas)
    }
}
