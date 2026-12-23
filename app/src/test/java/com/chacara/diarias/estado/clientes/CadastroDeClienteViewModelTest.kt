package com.chacara.diarias.estado.clientes

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
}
