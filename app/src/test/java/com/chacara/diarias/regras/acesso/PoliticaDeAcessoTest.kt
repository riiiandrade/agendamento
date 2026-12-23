package com.chacara.diarias.regras.acesso

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoliticaDeAcessoTest {
    @Test
    fun exigeAutenticacaoQuandoAtivadaENaoAutenticado() {
        assertTrue(PoliticaDeAcesso(bloqueioAoAbrir = true).precisaAutenticar(autenticadoNaSessao = false))
    }

    @Test
    fun naoExigeQuandoJaAutenticadoNaSessao() {
        assertFalse(PoliticaDeAcesso(bloqueioAoAbrir = true).precisaAutenticar(autenticadoNaSessao = true))
    }

    @Test
    fun naoExigeQuandoBloqueioDesativado() {
        assertFalse(PoliticaDeAcesso(bloqueioAoAbrir = false).precisaAutenticar(autenticadoNaSessao = false))
    }
}
