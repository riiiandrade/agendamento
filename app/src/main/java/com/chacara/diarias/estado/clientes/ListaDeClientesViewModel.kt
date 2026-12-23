package com.chacara.diarias.estado.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDaListaDeClientes(
    val termoDeBusca: String = "",
    val clientes: List<DadosDoCliente> = emptyList(),
)

class ListaDeClientesViewModel(
    private val cadastroDeClientes: CadastroDeClientes,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDaListaDeClientes())
    val estado: StateFlow<EstadoDaListaDeClientes> = estadoInterno.asStateFlow()

    private var observacao: Job? = null

    init {
        observarBusca("")
    }

    fun atualizarBusca(termo: String) {
        estadoInterno.update { it.copy(termoDeBusca = termo) }
        observarBusca(termo)
    }

    private fun observarBusca(termo: String) {
        observacao?.cancel()
        observacao = viewModelScope.launch {
            cadastroDeClientes.buscarPorNome(termo).collect { lista ->
                estadoInterno.update { it.copy(clientes = lista.map { cliente -> cliente.paraExibicao() }) }
            }
        }
    }
}
