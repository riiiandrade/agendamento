package com.chacara.diarias.regras.valores

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValorTest {
    @Test
    fun converteReaisEmCentavos() {
        assertEquals(45000L, Valor.deReais("450.00").emCentavos())
    }

    @Test
    fun aceitaVirgulaComoSeparadorDecimal() {
        assertEquals(Valor.deCentavos(45050), Valor.deReais("450,50"))
    }

    @Test
    fun somaDoisValores() {
        val soma = Valor.deReais("10.10") + Valor.deReais("0.95")
        assertEquals(Valor.deCentavos(1105), soma)
    }

    @Test
    fun subtraiValorMenor() {
        assertEquals(Valor.deReais("2.00"), Valor.deReais("5.00") - Valor.deReais("3.00"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun naoPermiteValorNegativo() {
        Valor.deCentavos(-1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun naoPermiteSubtracaoQueFiqueNegativa() {
        Valor.deReais("1.00") - Valor.deReais("2.00")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejeitaTextoInvalido() {
        Valor.deReais("abc")
    }

    @Test
    fun comparaValores() {
        assertTrue(Valor.deReais("5.00") >= Valor.deReais("5.00"))
        assertTrue(Valor.deReais("4.99") < Valor.deReais("5.00"))
    }

    @Test
    fun zeroEhElementoNeutro() {
        assertEquals(Valor.deReais("7.00"), Valor.ZERO + Valor.deReais("7.00"))
    }

    @Test
    fun formataEmReais() {
        assertEquals("450,00", Valor.deReais("450").emTextoDeReais())
    }
}
