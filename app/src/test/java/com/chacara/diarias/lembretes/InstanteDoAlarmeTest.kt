package com.chacara.diarias.lembretes

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class InstanteDoAlarmeTest {
    private val horario = LocalDateTime.of(2026, 2, 10, 8, 0)

    @Test
    fun converteParaMilissegundosNoFusoInformado() {
        val saoPaulo = InstanteDoAlarme(ZoneId.of("America/Sao_Paulo"))

        assertEquals(1770721200000L, saoPaulo.emMilissegundos(horario))
    }

    @Test
    fun fusosDiferentesGeramInstantesDiferentes() {
        val utc = InstanteDoAlarme(ZoneId.of("UTC"))

        assertEquals(1770710400000L, utc.emMilissegundos(horario))
    }
}
