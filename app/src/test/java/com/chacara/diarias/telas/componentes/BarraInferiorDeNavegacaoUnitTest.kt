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
    fun especificacaoDeTrocaDeFolhaDefine90GrausEm250msERespeitaReducaoEDiaAtual() {
        val normal = especificacaoDeTrocaDeFolha(reduzirAnimacoes = false)
        assertTrue(normal.ativa)
        assertEquals(90f, normal.anguloFinalGraus)
        assertEquals(250, normal.duracaoMs)

        val reduzida = especificacaoDeTrocaDeFolha(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoMs)

        assertEquals("5", numeroDaFolhaDeAgendamentos(5))
        assertEquals("24", numeroDaFolhaDeAgendamentos(24))
        assertEquals(24, proximoNumeroDaFolha(diaAtualDoAparelho = 24))
        assertEquals(25, proximoNumeroDaFolha(diaAtualDoAparelho = 25))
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
