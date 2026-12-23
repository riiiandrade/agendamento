package com.chacara.diarias.dados.conversores

import org.junit.Assert.assertEquals
import org.junit.Test

class NormalizadorDeBuscaTest {
    private val normalizador = NormalizadorDeBusca()

    @Test
    fun removeAcentosEMaiusculas() {
        assertEquals("angela", normalizador.normalizar("Ângela"))
        assertEquals("jose", normalizador.normalizar("JOSÉ"))
        assertEquals("erica", normalizador.normalizar("érica"))
    }

    @Test
    fun removeEspacosDasPontasEMantemCedilhaSemMarca() {
        assertEquals("conceicao silva", normalizador.normalizar("  Conceição Silva "))
    }
}
