package com.chacara.diarias.estado.calendario

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.CalendarioDoMes
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeDatasBloqueadasEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarioViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun exibeSituacaoDosDiasDoMesObservado() = runTest {
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val janeiro = YearMonth.of(2027, 1)
        val periodo = Periodo(LocalDateTime.of(2027, 1, 10, 14, 0), LocalDateTime.of(2027, 1, 11, 12, 0))
        repositorioDeReservas.salvar(Reserva.nova(IdDoCliente(1), periodo, Valor.deReais("300"), null))
        repositorioDeBloqueios.bloquear(DataBloqueada(LocalDate.of(2027, 1, 15), "Manutenção"))

        val viewModel = CalendarioViewModel(CalendarioDoMes(repositorioDeReservas, repositorioDeBloqueios), janeiro)
        advanceUntilIdle()

        assertEquals(janeiro, viewModel.estado.value.mesAtual)
        assertEquals(SituacaoDoDia.RESERVADO, viewModel.estado.value.dias[LocalDate.of(2027, 1, 10)])
        assertEquals(SituacaoDoDia.BLOQUEADO, viewModel.estado.value.dias[LocalDate.of(2027, 1, 15)])
        assertEquals(SituacaoDoDia.LIVRE, viewModel.estado.value.dias[LocalDate.of(2027, 1, 20)])
    }

    @Test
    fun avancaEVoltaMesAtualizandoEstado() = runTest {
        val calendario = CalendarioDoMes(RepositorioDeReservasEmMemoria(), RepositorioDeDatasBloqueadasEmMemoria())
        val viewModel = CalendarioViewModel(calendario, YearMonth.of(2027, 1))
        advanceUntilIdle()

        viewModel.avancarMes()
        advanceUntilIdle()
        assertEquals(YearMonth.of(2027, 2), viewModel.estado.value.mesAtual)

        viewModel.voltarMes()
        advanceUntilIdle()
        assertEquals(YearMonth.of(2027, 1), viewModel.estado.value.mesAtual)
    }

    @Test
    fun selecionaDiaAtualizandoDiaSelecionado() = runTest {
        val calendario = CalendarioDoMes(RepositorioDeReservasEmMemoria(), RepositorioDeDatasBloqueadasEmMemoria())
        val viewModel = CalendarioViewModel(calendario, YearMonth.of(2027, 1))
        val dia = LocalDate.of(2027, 1, 23)

        viewModel.selecionarDia(dia)
        advanceUntilIdle()

        assertEquals(dia, viewModel.estado.value.diaSelecionado)
    }

    @Test
    fun listaReservasDoMesEmOrdemDeEntradaEFiltraAoSelecionarDia() = runTest {
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val idMariana = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("49999990001"), null),
        )
        val idCarlos = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Carlos Souza"), Telefone("49999990002"), null),
        )
        val janeiro = YearMonth.of(2027, 1)
        repositorioDeReservas.salvar(
            Reserva.nova(
                idCarlos,
                Periodo(LocalDateTime.of(2027, 1, 20, 14, 0), LocalDateTime.of(2027, 1, 22, 12, 0)),
                Valor.deReais("600"),
                null,
            ),
        )
        repositorioDeReservas.salvar(
            Reserva.nova(
                idMariana,
                Periodo(LocalDateTime.of(2027, 1, 10, 14, 0), LocalDateTime.of(2027, 1, 11, 12, 0)),
                Valor.deReais("300"),
                null,
            ),
        )
        repositorioDeReservas.salvar(
            Reserva.nova(
                idMariana,
                Periodo(LocalDateTime.of(2027, 2, 5, 14, 0), LocalDateTime.of(2027, 2, 6, 12, 0)),
                Valor.deReais("300"),
                null,
            ),
        )

        val viewModel = CalendarioViewModel(
            calendarioDoMes = CalendarioDoMes(repositorioDeReservas, repositorioDeBloqueios),
            mesInicial = janeiro,
            repositorioDeReservas = repositorioDeReservas,
            repositorioDeClientes = repositorioDeClientes,
        )
        advanceUntilIdle()

        val doMes = viewModel.estado.value.reservasExibidas
        assertEquals(2, doMes.size)
        assertEquals("Mariana Silva", doMes[0].nomeDoCliente)
        assertEquals("10/01 a 11/01", doMes[0].periodoTexto)
        assertEquals("Carlos Souza", doMes[1].nomeDoCliente)
        assertEquals("20/01 a 22/01", doMes[1].periodoTexto)

        viewModel.selecionarDia(LocalDate.of(2027, 1, 10))
        advanceUntilIdle()

        val doDia = viewModel.estado.value.reservasExibidas
        assertEquals(1, doDia.size)
        assertEquals("Mariana Silva", doDia[0].nomeDoCliente)
        assertEquals("10/01 a 11/01", doDia[0].periodoTexto)

        viewModel.avancarMes()
        advanceUntilIdle()

        assertEquals(null, viewModel.estado.value.diaSelecionado)
        val deFevereiro = viewModel.estado.value.reservasExibidas
        assertEquals(1, deFevereiro.size)
        assertEquals("05/02 a 06/02", deFevereiro[0].periodoTexto)
    }
}
