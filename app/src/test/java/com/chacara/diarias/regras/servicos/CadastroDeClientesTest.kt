package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.ResultadoDaExclusaoDeCliente
import com.chacara.diarias.regras.clientes.ResultadoDoCadastro
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    @Test
    fun excluiClienteSemReservas() = runTest {
        val ana = cadastrarCliente("Ana")
        val bruno = cadastrarCliente("Bruno")
        reservas.salvar(reservaDe(bruno))

        val resultado = cadastro.excluir(ana)

        assertEquals(ResultadoDaExclusaoDeCliente.Excluido, resultado)
        assertNull(clientes.buscarPorId(ana))
        assertNotNull(clientes.buscarPorId(bruno))
        assertEquals(1, reservas.listarTodas().quantidade())
    }

    @Test
    fun recusaExcluirClienteComReservasSemApagarNada() = runTest {
        val ana = cadastrarCliente("Ana")
        val idDaReserva = reservas.salvar(reservaDe(ana))

        val resultado = cadastro.excluir(ana)

        assertEquals(ResultadoDaExclusaoDeCliente.ClienteComReservas, resultado)
        assertNotNull(clientes.buscarPorId(ana))
        assertNotNull(reservas.buscarPorId(idDaReserva))
    }

    @Test
    fun excluirClienteInexistenteRetornaInexistente() = runTest {
        assertEquals(ResultadoDaExclusaoDeCliente.ClienteInexistente, cadastro.excluir(IdDoCliente(99)))
    }

    private suspend fun cadastrarCliente(nome: String): IdDoCliente {
        val resultado = cadastro.cadastrar(nome, "11987654321", null) as ResultadoDoCadastro.Cadastrado
        return resultado.id
    }

    private fun reservaDe(idDoCliente: IdDoCliente): Reserva {
        val periodo = Periodo(LocalDateTime.of(2026, 1, 10, 14, 0), LocalDateTime.of(2026, 1, 11, 12, 0))
        return Reserva.nova(idDoCliente, periodo, Valor.deReais("450.00"), null)
    }
}
