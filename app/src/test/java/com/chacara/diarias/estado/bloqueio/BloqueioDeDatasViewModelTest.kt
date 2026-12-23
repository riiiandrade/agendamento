package com.chacara.diarias.estado.bloqueio

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.BloqueioDeDatas
import com.chacara.diarias.regras.servicos.CalendarioDoMes
import com.chacara.diarias.regras.servicos.RepositorioDeDatasBloqueadasEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BloqueioDeDatasViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun bloqueiaDatasLivresSelecionadasComMotivo() = runTest {
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val viewModel = BloqueioDeDatasViewModel(
            bloqueioDeDatas = BloqueioDeDatas(repositorioDeReservas, repositorioDeBloqueios),
            calendarioDoMes = CalendarioDoMes(repositorioDeReservas, repositorioDeBloqueios),
            mesInicial = YearMonth.of(2027, 1),
        )
        advanceUntilIdle()

        val dia15 = LocalDate.of(2027, 1, 15)
        val dia16 = LocalDate.of(2027, 1, 16)
        viewModel.alternarSelecaoDaData(dia15)
        viewModel.alternarSelecaoDaData(dia16)
        viewModel.atualizarMotivo("Manutenção")
        viewModel.confirmarBloqueio()
        advanceUntilIdle()

        assertTrue(viewModel.estado.value.bloqueioSalvo)
        assertTrue(repositorioDeBloqueios.listarTodas().contem(dia15))
        assertTrue(repositorioDeBloqueios.listarTodas().contem(dia16))
    }

    @Test
    fun recusaBloqueioQuandoDiaPossuiReserva() = runTest {
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val periodo = Periodo(LocalDateTime.of(2027, 1, 20, 14, 0), LocalDateTime.of(2027, 1, 21, 12, 0))
        repositorioDeReservas.salvar(Reserva.nova(IdDoCliente(1), periodo, Valor.deReais("300"), null))

        val viewModel = BloqueioDeDatasViewModel(
            bloqueioDeDatas = BloqueioDeDatas(repositorioDeReservas, repositorioDeBloqueios),
            calendarioDoMes = CalendarioDoMes(repositorioDeReservas, repositorioDeBloqueios),
            mesInicial = YearMonth.of(2027, 1),
        )
        advanceUntilIdle()

        viewModel.alternarSelecaoDaData(LocalDate.of(2027, 1, 20))
        viewModel.confirmarBloqueio()
        advanceUntilIdle()

        assertFalse(viewModel.estado.value.bloqueioSalvo)
        assertNotNull(viewModel.estado.value.mensagemDeErro)
    }
}
