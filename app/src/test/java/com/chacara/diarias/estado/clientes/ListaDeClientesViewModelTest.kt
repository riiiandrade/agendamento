package com.chacara.diarias.estado.clientes

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListaDeClientesViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun filtraClientesPeloTermoDeBusca() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        repositorioDeClientes.salvar(Cliente(IdDoCliente.NOVO, Nome("Carlos Andrade"), Telefone("11987654321"), null))
        repositorioDeClientes.salvar(Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11912345678"), null))

        val cadastro = CadastroDeClientes(repositorioDeClientes, RepositorioDeReservasEmMemoria())
        val viewModel = ListaDeClientesViewModel(cadastro)
        advanceUntilIdle()
        assertEquals(2, viewModel.estado.value.clientes.size)

        viewModel.atualizarBusca("mari")
        advanceUntilIdle()
        assertEquals(1, viewModel.estado.value.clientes.size)
        assertEquals("Mariana Silva", viewModel.estado.value.clientes.first().nome)
    }
}
