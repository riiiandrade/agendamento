package com.chacara.diarias.estado.clientes

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FichaDoClienteViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun carregaDadosDoClienteESuasReservas() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Pedro Santos"), Telefone("11987654321"), null),
        )
        val periodo = Periodo(LocalDateTime.of(2027, 1, 10, 14, 0), LocalDateTime.of(2027, 1, 12, 12, 0))
        repositorioDeReservas.salvar(Reserva.nova(idCliente, periodo, Valor.deReais("600"), Valor.deReais("600")))

        val cadastro = CadastroDeClientes(repositorioDeClientes, repositorioDeReservas)
        val viewModel = FichaDoClienteViewModel(idCliente, repositorioDeClientes, cadastro)
        advanceUntilIdle()

        assertEquals("Pedro Santos", viewModel.estado.value.cliente?.nome)
        assertEquals(1, viewModel.estado.value.reservas.size)
    }
}
