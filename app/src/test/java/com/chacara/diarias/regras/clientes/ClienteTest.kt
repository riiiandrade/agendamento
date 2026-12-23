package com.chacara.diarias.regras.clientes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClienteTest {
    @Test(expected = IllegalArgumentException::class)
    fun nomeVazioEhInvalido() {
        Nome("   ")
    }

    @Test
    fun nomeRemoveEspacosDasPontas() {
        assertEquals("Mariana Silva", Nome("  Mariana Silva ").emTexto())
    }

    @Test(expected = IllegalArgumentException::class)
    fun telefoneVazioEhInvalido() {
        Telefone("")
    }

    @Test(expected = IllegalArgumentException::class)
    fun telefoneComDigitosDeMenosEhInvalido() {
        Telefone("123456789")
    }

    @Test
    fun telefoneRemoveMascara() {
        assertEquals("11987654321", Telefone("(11) 98765-4321").emDigitos())
    }

    @Test
    fun telefoneFixoTemDezDigitos() {
        assertEquals("1133334444", Telefone("(11) 3333-4444").emDigitos())
    }

    @Test
    fun cpfValidoEhAceitoEFormatado() {
        assertEquals("529.982.247-25", Cpf("52998224725").formatado())
    }

    @Test
    fun cpfAceitaMascara() {
        assertEquals("52998224725", Cpf("529.982.247-25").emDigitos())
    }

    @Test(expected = IllegalArgumentException::class)
    fun cpfComDigitoVerificadorErradoEhInvalido() {
        Cpf("52998224724")
    }

    @Test(expected = IllegalArgumentException::class)
    fun cpfComTodosDigitosIguaisEhInvalido() {
        Cpf("11111111111")
    }

    @Test(expected = IllegalArgumentException::class)
    fun cpfComTamanhoErradoEhInvalido() {
        Cpf("1234")
    }

    @Test
    fun clienteSemCpfEhValido() {
        val cliente = Cliente(IdDoCliente.NOVO, Nome("Ana"), Telefone("11987654321"), null)
        assertNull(cliente.paraExibicao().cpf)
    }

    @Test
    fun clienteExpoeDadosParaExibicao() {
        val cliente = Cliente(IdDoCliente(3), Nome("Ana"), Telefone("11987654321"), Cpf("52998224725"))
        val dados = cliente.paraExibicao()
        assertEquals(3L, dados.id)
        assertEquals("Ana", dados.nome)
        assertEquals("(11) 98765-4321", dados.telefone)
        assertEquals("529.982.247-25", dados.cpf)
    }
}
