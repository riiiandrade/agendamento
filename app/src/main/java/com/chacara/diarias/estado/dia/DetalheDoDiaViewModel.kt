package com.chacara.diarias.estado.dia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.servicos.BloqueioDeDatas
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ItemDeReservaDoDia(
    val id: Long,
    val nomeDoCliente: String,
    val horarioEntrada: String,
    val horarioSaida: String,
    val status: StatusDePagamento,
)

data class EstadoDoDetalheDoDia(
    val data: LocalDate,
    val reservas: List<ItemDeReservaDoDia> = emptyList(),
    val bloqueado: Boolean = false,
    val motivoDoBloqueio: String? = null,
)

class DetalheDoDiaViewModel(
    private val data: LocalDate,
    private val repositorioDeReservas: RepositorioDeReservas,
    private val repositorioDeClientes: RepositorioDeClientes,
    private val bloqueioDeDatas: BloqueioDeDatas,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDoDetalheDoDia(data = data))
    val estado: StateFlow<EstadoDoDetalheDoDia> = estadoInterno.asStateFlow()

    init {
        observarDia()
    }

    fun desbloquearDia() {
        viewModelScope.launch {
            bloqueioDeDatas.desbloquear(data)
        }
    }

    private fun observarDia() {
        viewModelScope.launch {
            combine(
                repositorioDeReservas.observarTodas(),
                repositorioDeClientes.observarPorNome(""),
                bloqueioDeDatas.observar(),
            ) { reservas, clientes, bloqueios ->
                montarEstado(reservas, clientes, bloqueios)
            }.collect { novoEstado ->
                estadoInterno.value = novoEstado
            }
        }
    }

    private fun montarEstado(
        reservas: Reservas,
        clientes: Clientes,
        bloqueios: DatasBloqueadas,
    ): EstadoDoDetalheDoDia {
        val itens = reservas.doDia(data).map { montarItem(it, clientes) }
        val bloqueio = bloqueios.paraExibicao().firstOrNull { it.data == data }
        return EstadoDoDetalheDoDia(
            data = data,
            reservas = itens,
            bloqueado = bloqueio != null,
            motivoDoBloqueio = bloqueio?.motivo,
        )
    }

    private fun montarItem(reserva: Reserva, clientes: Clientes): ItemDeReservaDoDia {
        val dados = reserva.paraExibicao()
        val nome = clientes.buscar(reserva.idDoCliente)?.paraExibicao()?.nome ?: CLIENTE_NAO_ENCONTRADO
        return ItemDeReservaDoDia(
            id = dados.id,
            nomeDoCliente = nome,
            horarioEntrada = FORMATADOR_HORA.format(dados.periodo.entrada),
            horarioSaida = FORMATADOR_HORA.format(dados.periodo.saida),
            status = dados.status,
        )
    }

    private companion object {
        const val CLIENTE_NAO_ENCONTRADO = "Cliente"
        val FORMATADOR_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}
