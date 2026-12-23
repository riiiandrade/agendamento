package com.chacara.diarias.dados.conversores

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversorDeMomentoTest {
    private val saoPaulo = ZoneId.of("America/Sao_Paulo")
    private val tokyo = ZoneId.of("Asia/Tokyo")
    private val momento = LocalDateTime.of(2026, 1, 23, 14, 0)

    @Test
    fun converteParaMilissegundosNoFusoInformado() {
        val milissegundos = ConversorDeMomento(saoPaulo).paraMilissegundos(momento)

        assertEquals(1769187600000L, milissegundos)
    }

    @Test
    fun mesmoMomentoEmFusosDiferentesGeraMilissegundosDiferentes() {
        val emSaoPaulo = ConversorDeMomento(saoPaulo).paraMilissegundos(momento)
        val emTokyo = ConversorDeMomento(tokyo).paraMilissegundos(momento)

        assertEquals(12 * 3600 * 1000L, emSaoPaulo - emTokyo)
    }

    @Test
    fun voltaAoMesmoMomentoNoMesmoFuso() {
        val conversor = ConversorDeMomento(saoPaulo)

        val volta = conversor.paraDataHora(conversor.paraMilissegundos(momento))

        assertEquals(momento, volta)
    }

    @Test
    fun converteDataParaEpochDiaEVolta() {
        val data = LocalDate.of(2026, 2, 14)
        val conversor = ConversorDeMomento(saoPaulo)

        assertEquals(data, conversor.paraData(conversor.paraEpochDia(data)))
    }
}
