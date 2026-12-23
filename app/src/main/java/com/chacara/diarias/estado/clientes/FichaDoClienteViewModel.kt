package com.chacara.diarias.estado.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.reservas.DadosDaReserva
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDaFichaDoCliente(
    val cliente: DadosDoCliente? = null,
    val reservas: List<DadosDaReserva> = emptyList(),
)

class FichaDoClienteViewModel(
    private val idDoCliente: IdDoCliente,
    private val repositorioDeClientes: RepositorioDeClientes,
    private val cadastroDeClientes: CadastroDeClientes,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDaFichaDoCliente())
    val estado: StateFlow<EstadoDaFichaDoCliente> = estadoInterno.asStateFlow()

    init {
        carregarCliente()
        observarReservas()
    }

    private fun carregarCliente() {
        viewModelScope.launch {
            val cliente = repositorioDeClientes.buscarPorId(idDoCliente)?.paraExibicao()
            estadoInterno.update { it.copy(cliente = cliente) }
        }
    }

    private fun observarReservas() {
        viewModelScope.launch {
            cadastroDeClientes.reservasDoCliente(idDoCliente).collect { lista ->
                estadoInterno.update { it.copy(reservas = lista.map { reserva -> reserva.paraExibicao() }) }
            }
        }
    }
}
