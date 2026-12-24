package com.chacara.diarias.telas.dia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PainelAnimadoDoDiaUnitTest {

    @Test
    fun usa250msQuandoAnimacoesAtivasEZeroQuandoReduzidas() {
        val normal = configuracaoDoPainelDoDia(reduzirAnimacoes = false)
        assertTrue(normal.animado)
        assertEquals(250, normal.duracaoEmMilissegundos)

        val reduzida = configuracaoDoPainelDoDia(reduzirAnimacoes = true)
        assertFalse(reduzida.animado)
        assertEquals(0, reduzida.duracaoEmMilissegundos)
    }
}
