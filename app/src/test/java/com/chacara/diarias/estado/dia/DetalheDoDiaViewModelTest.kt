package com.chacara.diarias.estado.dia

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.BloqueioDeDatas
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeDatasBloqueadasEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetalheDoDiaViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun listaReservasDoDiaComNomeDoClienteEStatus() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Carlos Andrade"), Telefone("11987654321"), null),
        )
        val data = LocalDate.of(2027, 1, 23)
        val periodo = Periodo(LocalDateTime.of(2027, 1, 23, 9, 0), LocalDateTime.of(2027, 1, 23, 18, 0))
        repositorioDeReservas.salvar(Reserva.nova(idCliente, periodo, Valor.deReais("450"), Valor.deReais("450")))

        val viewModel = DetalheDoDiaViewModel(
            data = data,
            repositorioDeReservas = repositorioDeReservas,
            repositorioDeClientes = repositorioDeClientes,
            bloqueioDeDatas = BloqueioDeDatas(repositorioDeReservas, repositorioDeBloqueios),
        )
        advanceUntilIdle()

        assertEquals(1, viewModel.estado.value.reservas.size)
        assertEquals("Carlos Andrade", viewModel.estado.value.reservas.first().nomeDoCliente)
        assertEquals(StatusDePagamento.PAGO, viewModel.estado.value.reservas.first().status)
        assertFalse(viewModel.estado.value.bloqueado)
    }

    @Test
    fun exibeBloqueioEDesbloqueiaDia() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val repositorioDeBloqueios = RepositorioDeDatasBloqueadasEmMemoria()
        val data = LocalDate.of(2027, 1, 15)
        repositorioDeBloqueios.bloquear(DataBloqueada(data, "Manutenção"))

        val viewModel = DetalheDoDiaViewModel(
            data = data,
            repositorioDeReservas = repositorioDeReservas,
            repositorioDeClientes = repositorioDeClientes,
            bloqueioDeDatas = BloqueioDeDatas(repositorioDeReservas, repositorioDeBloqueios),
        )
        advanceUntilIdle()

        assertTrue(viewModel.estado.value.bloqueado)
        assertEquals("Manutenção", viewModel.estado.value.motivoDoBloqueio)

        viewModel.desbloquearDia()
        advanceUntilIdle()

        assertFalse(viewModel.estado.value.bloqueado)
    }
}
