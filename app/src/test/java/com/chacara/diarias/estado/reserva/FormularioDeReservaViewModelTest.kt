package com.chacara.diarias.estado.reserva

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.AgendadorDeLembretesEmMemoria
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import com.chacara.diarias.regras.servicos.PreferenciaDeAntecedenciaEmMemoria
import com.chacara.diarias.regras.servicos.PreferenciaDeTabelaEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeDatasBloqueadasEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.servicos.SugestaoDePreco
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormularioDeReservaViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    private val relogio = Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC)

    @Test
    fun sugereValorAutomaticamenteAoAlterarDatasESalvaReservaValida() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11987654321"), null),
        )
        val viewModel = criarViewModel(repositorioDeClientes, repositorioDeReservas, repositorioDeBloqueios)
        advanceUntilIdle()

        viewModel.atualizarBuscaDeCliente("Mariana")
        advanceUntilIdle()
        assertEquals(1, viewModel.estado.value.clientesEncontrados.size)

        viewModel.selecionarCliente(viewModel.estado.value.clientesEncontrados.first())
        viewModel.atualizarEntrada(LocalDate.of(2027, 1, 23), LocalTime.of(14, 0))
        viewModel.atualizarSaida(LocalDate.of(2027, 1, 25), LocalTime.of(12, 0))
        advanceUntilIdle()

        // 23/01 (sáb = 200) + 24/01 (dom = 200) = 400,00
        assertEquals("400,00", viewModel.estado.value.valorTotalTexto)
        assertTrue(viewModel.estado.value.valorCalculadoAutomaticamente)

        viewModel.atualizarValorRecebido("200,00")
        viewModel.salvar()
        advanceUntilIdle()

        assertTrue(viewModel.estado.value.salvaComSucesso)
        assertEquals(1, repositorioDeReservas.listarTodas().quantidade())
        assertEquals(idCliente, repositorioDeReservas.listarTodas().first().idDoCliente)
    }

    @Test
    fun exibeErroQuandoPeriodoConflitaComReservaOuDiaBloqueado() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Pedro Santos"), Telefone("11987654321"), null),
        )
        repositorioDeBloqueios.bloquear(DataBloqueada(LocalDate.of(2027, 1, 15), "Manutenção"))
        val periodoExistente = Periodo(LocalDateTime.of(2027, 1, 20, 14, 0), LocalDateTime.of(2027, 1, 21, 12, 0))
        repositorioDeReservas.salvar(Reserva.nova(idCliente, periodoExistente, Valor.deReais("200"), null))

        val viewModel = criarViewModel(repositorioDeClientes, repositorioDeReservas, repositorioDeBloqueios)
        advanceUntilIdle()

        viewModel.selecionarClientePorId(idCliente)
        advanceUntilIdle()
        viewModel.atualizarEntrada(LocalDate.of(2027, 1, 15), LocalTime.of(14, 0))
        viewModel.atualizarSaida(LocalDate.of(2027, 1, 16), LocalTime.of(12, 0))
        advanceUntilIdle()
        viewModel.salvar()
        advanceUntilIdle()
        assertEquals("O período inclui um dia bloqueado.", viewModel.estado.value.mensagemDeErro)

        viewModel.atualizarEntrada(LocalDate.of(2027, 1, 20), LocalTime.of(15, 0))
        viewModel.atualizarSaida(LocalDate.of(2027, 1, 21), LocalTime.of(10, 0))
        advanceUntilIdle()
        viewModel.salvar()
        advanceUntilIdle()
        assertEquals("O período conflita com outra reserva.", viewModel.estado.value.mensagemDeErro)
    }

    private fun criarViewModel(
        repositorioDeClientes: RepositorioDeClientesEmMemoria,
        repositorioDeReservas: RepositorioDeReservasEmMemoria,
        repositorioDeBloqueios: RepositorioDeDatasBloqueadasEmMemoria,
    ): FormularioDeReservaViewModel {
        val lembretes = LembretesDeReservas(
            repositorioDeClientes,
            PreferenciaDeAntecedenciaEmMemoria(),
            AgendadorDeLembretesEmMemoria(),
            relogio,
        )
        val agendamento = AgendamentoDeReservas(
            repositorioDeReservas,
            repositorioDeBloqueios,
            SugestaoDePreco(PreferenciaDeTabelaEmMemoria()),
            lembretes,
        )
        val cadastro = CadastroDeClientes(repositorioDeClientes, repositorioDeReservas)
        return FormularioDeReservaViewModel(
            agendamento = agendamento,
            cadastroDeClientes = cadastro,
            repositorioDeReservas = repositorioDeReservas,
            repositorioDeClientes = repositorioDeClientes,
            dataInicial = LocalDate.of(2027, 1, 10),
        )
    }
}
