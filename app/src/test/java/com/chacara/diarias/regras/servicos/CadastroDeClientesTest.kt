package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.ResultadoDoCadastro
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CadastroDeClientesTest {
    private val clientes = RepositorioDeClientesEmMemoria()
    private val reservas = RepositorioDeReservasEmMemoria()
    private val cadastro = CadastroDeClientes(clientes, reservas)

    @Test
    fun cadastraClienteValidoSemCpf() = runTest {
        val resultado = cadastro.cadastrar("Ana", "(11) 98765-4321", null)
        assertTrue(resultado is ResultadoDoCadastro.Cadastrado)
        assertEquals(1, cadastro.buscarPorNome("").first().quantidade())
    }

    @Test
    fun cpfEmBrancoEhTratadoComoAusente() = runTest {
        val resultado = cadastro.cadastrar("Ana", "11987654321", "  ")
        assertTrue(resultado is ResultadoDoCadastro.Cadastrado)
    }

    @Test
    fun rejeitaNomeVazio() = runTest {
        val resultado = cadastro.cadastrar("", "11987654321", null)
        assertTrue(resultado is ResultadoDoCadastro.DadosInvalidos)
        assertEquals(0, cadastro.buscarPorNome("").first().quantidade())
    }

    @Test
    fun rejeitaTelefoneInvalido() = runTest {
        assertTrue(cadastro.cadastrar("Ana", "123", null) is ResultadoDoCadastro.DadosInvalidos)
    }

    @Test
    fun rejeitaCpfInvalido() = runTest {
        assertTrue(cadastro.cadastrar("Ana", "11987654321", "111.111.111-11") is ResultadoDoCadastro.DadosInvalidos)
    }

    @Test
    fun editaClienteExistente() = runTest {
        val cadastrado = cadastro.cadastrar("Ana", "11987654321", null) as ResultadoDoCadastro.Cadastrado
        val editado = cadastro.editar(cadastrado.id, "Ana Souza", "11987654321", "529.982.247-25")
        assertTrue(editado is ResultadoDoCadastro.Cadastrado)
        val lista = cadastro.buscarPorNome("souza").first()
        assertEquals("Ana Souza", lista.first().paraExibicao().nome)
    }

    @Test
    fun editarClienteInexistenteRetornaInexistente() = runTest {
        val resultado = cadastro.editar(IdDoCliente(99), "Ana", "11987654321", null)
        assertEquals(ResultadoDoCadastro.ClienteInexistente, resultado)
    }

    @Test
    fun buscaPorNomeIgnoraMaiusculas() = runTest {
        cadastro.cadastrar("Mariana", "11987654321", null)
        cadastro.cadastrar("Bruno", "11987654322", null)
        assertEquals(1, cadastro.buscarPorNome("MARI").first().quantidade())
    }
}
