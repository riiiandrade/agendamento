package com.chacara.diarias.telas.componentes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarraInferiorDeNavegacaoUnitTest {

    @Test
    fun capsulaFlutuanteNuncaExibeEfeitoDeToqueERespeitaReducaoDeAnimacoes() {
        val normal = configuracaoDaCapsula(reduzirAnimacoes = false)
        assertTrue(normal.animada)
        assertEquals(250, normal.duracaoDeslizeMs)
        assertFalse(normal.exibirOndaDeToque)

        val reduzida = configuracaoDaCapsula(reduzirAnimacoes = true)
        assertFalse(reduzida.animada)
        assertEquals(0, reduzida.duracaoDeslizeMs)
        assertFalse(reduzida.exibirOndaDeToque)
    }

    @Test
    fun primeiraAbaExibeRotuloAgendamentos() {
        assertEquals("Agendamentos", AbaPrincipal.CALENDARIO.rotulo)
    }

    @Test
    fun especificacaoDeVirarPaginaDefine15GrausEm300msERespeitaReducao() {
        val normal = especificacaoDeVirarPagina(reduzirAnimacoes = false)
        assertTrue(normal.ativa)
        assertEquals(15f, normal.anguloMaximoGraus)
        assertEquals(300, normal.duracaoMs)

        val reduzida = especificacaoDeVirarPagina(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoMs)
    }

    @Test
    fun especificacaoDePulinhoDefine4dpEm250msERespeitaReducao() {
        val normal = especificacaoDePulinho(reduzirAnimacoes = false)
        assertTrue(normal.ativa)
        assertEquals(4f, normal.alturaDp)
        assertEquals(250, normal.duracaoMs)

        val reduzida = especificacaoDePulinho(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoMs)
    }

    @Test
    fun especificacaoDeBarrasFinanceiroDefine120msDeAtrasoE250msPorBarra() {
        val normal = especificacaoDeBarrasFinanceiro(reduzirAnimacoes = false)
        assertTrue(normal.ativa)
        assertEquals(120, normal.atrasoEntreBarrasMs)
        assertEquals(250, normal.duracaoPorBarraMs)

        val reduzida = especificacaoDeBarrasFinanceiro(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoPorBarraMs)
    }

    @Test
    fun especificacaoDeGiroEngrenagemDefine360GrausEm400msERespeitaReducao() {
        val normal = especificacaoDeGiroEngrenagem(reduzirAnimacoes = false)
        assertTrue(normal.ativa)
        assertEquals(360f, normal.anguloTotalGraus)
        assertEquals(400, normal.duracaoMs)

        val reduzida = especificacaoDeGiroEngrenagem(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoMs)
    }
}
