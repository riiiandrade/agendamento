package com.chacara.diarias.regras.valores

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class QuantidadeDeDiasTest {
    private val dia = LocalDate.of(2026, 3, 10)

    @Test
    fun datasRepetidasContamUmaVez() {
        assertEquals(2, QuantidadeDeDias.dasDatas(listOf(dia, dia.plusDays(1), dia)).emNumero())
    }

    @Test
    fun semDatasDaZero() {
        assertEquals(0, QuantidadeDeDias.dasDatas(emptyList()).emNumero())
    }
}
