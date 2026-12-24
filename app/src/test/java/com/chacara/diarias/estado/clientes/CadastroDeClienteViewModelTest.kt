package com.chacara.diarias.estado.clientes

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.HistoricoDeReservas
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CadastroDeClienteViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun cadastraClienteValidoSemCpf() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val cadastro = CadastroDeClientes(repositorioDeClientes, RepositorioDeReservasEmMemoria())
        val viewModel = CadastroDeClienteViewModel(cadastro, repositorioDeClientes)

        viewModel.atualizarNome("Roberto Costa")
        viewModel.atualizarTelefone("11987654321")
        viewModel.salvar()
        advanceUntilIdle()

        assertNotNull(viewModel.estado.value.clienteSalvoId)
        assertNull(viewModel.estado.value.mensagemDeErro)
    }

    @Test
    fun exibeErroQuandoNomeOuTelefoneFaltam() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val cadastro = CadastroDeClientes(repositorioDeClientes, RepositorioDeReservasEmMemoria())
        val viewModel = CadastroDeClienteViewModel(cadastro, repositorioDeClientes)

        viewModel.atualizarNome("")
        viewModel.atualizarTelefone("123")
        viewModel.salvar()
        advanceUntilIdle()

        assertNull(viewModel.estado.value.clienteSalvoId)
        assertNotNull(viewModel.estado.value.mensagemDeErro)
    }

    @Test
    fun excluiClienteSemReservasAposConfirmacao() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11987654321"), null),
        )
        val cadastro = CadastroDeClientes(repositorioDeClientes, repositorioDeReservas)
        val viewModel = CadastroDeClienteViewModel(cadastro, repositorioDeClientes, idCliente)
        advanceUntilIdle()

        viewModel.solicitarExclusao()
        assertTrue(viewModel.estado.value.exibindoConfirmacaoDeExclusao)

        viewModel.confirmarExclusao()
        advanceUntilIdle()

        assertFalse(viewModel.estado.value.exibindoConfirmacaoDeExclusao)
        assertTrue(viewModel.estado.value.clienteExcluido)
        assertNull(repositorioDeClientes.buscarPorId(idCliente))
    }

    @Test
    fun recusaExclusaoQuandoClientePossuiReservas() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Carlos Andrade"), Telefone("11987654321"), null),
        )
        val periodo = Periodo(LocalDateTime.of(2027, 1, 10, 14, 0), LocalDateTime.of(2027, 1, 12, 12, 0))
        repositorioDeReservas.salvar(Reserva.nova(idCliente, periodo, Valor.deReais("400"), null))
        val cadastro = CadastroDeClientes(repositorioDeClientes, repositorioDeReservas)
        val viewModel = CadastroDeClienteViewModel(cadastro, repositorioDeClientes, idCliente)
        advanceUntilIdle()

        viewModel.solicitarExclusao()
        viewModel.confirmarExclusao()
        advanceUntilIdle()

        assertFalse(viewModel.estado.value.exibindoConfirmacaoDeExclusao)
        assertFalse(viewModel.estado.value.clienteExcluido)
        assertEquals(
            "Este cliente tem reservas e não pode ser excluído",
            viewModel.estado.value.mensagemDeErro,
        )
        assertNotNull(repositorioDeClientes.buscarPorId(idCliente))
    }

    @Test
    fun carregaHistoricoDoClienteNaEdicaoNaOrdemRecebidaComTotais() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11987654321"), null),
        )
        val periodoAntigo = Periodo(LocalDateTime.of(2027, 1, 5, 14, 0), LocalDateTime.of(2027, 1, 6, 12, 0))
        val periodoRecente = Periodo(LocalDateTime.of(2027, 2, 10, 14, 0), LocalDateTime.of(2027, 2, 12, 12, 0))
        val idAntigo = repositorioDeReservas.salvar(Reserva.nova(idCliente, periodoAntigo, Valor.deReais("300"), Valor.deReais("100")))
        val idRecente = repositorioDeReservas.salvar(Reserva.nova(idCliente, periodoRecente, Valor.deReais("600"), Valor.deReais("600")))

        val cadastro = CadastroDeClientes(repositorioDeClientes, repositorioDeReservas)
        val historico = HistoricoDeReservas(repositorioDeClientes, repositorioDeReservas)
        val viewModel = CadastroDeClienteViewModel(
            cadastroDeClientes = cadastro,
            repositorioDeClientes = repositorioDeClientes,
            idDoCliente = idCliente,
            acaoDeCarregarHistorico = historico::historicoDoCliente,
        )
        advanceUntilIdle()

        assertEquals(Valor.deReais("700"), viewModel.estado.value.totalPago)
        assertEquals(Valor.deReais("200"), viewModel.estado.value.totalEmAberto)
        assertEquals(2, viewModel.estado.value.historico.size)
        assertEquals(idRecente.valor, viewModel.estado.value.historico[0].idDaReserva)
        assertEquals(idAntigo.valor, viewModel.estado.value.historico[1].idDaReserva)
    }
}
