package com.chacara.diarias.acesso

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessaoDeAcessoTest {
    @Test
    fun comecaNaoAutenticada() {
        assertFalse(SessaoDeAcesso().estaAutenticada())
    }

    @Test
    fun ficaAutenticadaDepoisDeMarcar() {
        val sessao = SessaoDeAcesso()

        sessao.marcarComoAutenticada()

        assertTrue(sessao.estaAutenticada())
    }
}
