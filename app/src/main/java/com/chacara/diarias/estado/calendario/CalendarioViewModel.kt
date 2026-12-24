package com.chacara.diarias.estado.calendario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.servicos.CalendarioDoMes
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemDeReservaDoCalendario(
    val id: Long,
    val nomeDoCliente: String,
    val periodoTexto: String,
)

data class EstadoDoCalendario(
    val mesAtual: YearMonth,
    val dias: Map<LocalDate, SituacaoDoDia> = emptyMap(),
    val diaSelecionado: LocalDate? = null,
    val reservasExibidas: List<ItemDeReservaDoCalendario> = emptyList(),
)

class CalendarioViewModel(
    private val calendarioDoMes: CalendarioDoMes,
    mesInicial: YearMonth = YearMonth.now(),
    private val repositorioDeReservas: RepositorioDeReservas? = null,
    private val repositorioDeClientes: RepositorioDeClientes? = null,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDoCalendario(mesAtual = mesInicial))
    val estado: StateFlow<EstadoDoCalendario> = estadoInterno.asStateFlow()

    private val diaSelecionadoFluxo = MutableStateFlow<LocalDate?>(null)
    private var observacaoDoMes: Job? = null

    init {
        observarMes(mesInicial)
    }

    fun avancarMes() {
        trocarMes(estadoInterno.value.mesAtual.plusMonths(1))
    }

    fun voltarMes() {
        trocarMes(estadoInterno.value.mesAtual.minusMonths(1))
    }

    fun selecionarDia(data: LocalDate) {
        diaSelecionadoFluxo.value = data
        estadoInterno.update { it.copy(diaSelecionado = data) }
    }

    private fun trocarMes(novoMes: YearMonth) {
        diaSelecionadoFluxo.value = null
        estadoInterno.update { it.copy(mesAtual = novoMes, diaSelecionado = null) }
        observarMes(novoMes)
    }

    private fun observarMes(mes: YearMonth) {
        observacaoDoMes?.cancel()
        val reservasRepo = repositorioDeReservas
        val clientesRepo = repositorioDeClientes
        if (reservasRepo == null || clientesRepo == null) {
            observacaoDoMes = viewModelScope.launch {
                calendarioDoMes.observar(mes).collect { diasDoMes ->
                    estadoInterno.update { it.copy(dias = diasDoMes.paraExibicao()) }
                }
            }
            return
        }
        observacaoDoMes = viewModelScope.launch {
            combine(
                calendarioDoMes.observar(mes),
                reservasRepo.observarTodas(),
                clientesRepo.observarPorNome(""),
                diaSelecionadoFluxo,
            ) { diasDoMes, reservas, clientes, diaSelecionado ->
                estadoInterno.update { atual ->
                    atual.copy(
                        mesAtual = mes,
                        dias = diasDoMes.paraExibicao(),
                        diaSelecionado = diaSelecionado,
                        reservasExibidas = montarReservasExibidas(mes, diaSelecionado, reservas, clientes),
                    )
                }
            }.collect { }
        }
    }

    private fun montarReservasExibidas(
        mes: YearMonth,
        diaSelecionado: LocalDate?,
        reservas: Reservas,
        clientes: Clientes,
    ): List<ItemDeReservaDoCalendario> {
        val filtradas = selecionarReservas(mes, diaSelecionado, reservas)
        return filtradas.daMaisAntigaParaAMaisRecente().map { montarItem(it, clientes) }
    }

    private fun selecionarReservas(
        mes: YearMonth,
        diaSelecionado: LocalDate?,
        reservas: Reservas,
    ): Reservas {
        if (diaSelecionado != null) return reservas.doDia(diaSelecionado)
        return reservas.doMes(mes)
    }

    private fun montarItem(reserva: Reserva, clientes: Clientes): ItemDeReservaDoCalendario {
        val dados = reserva.paraExibicao()
        val nome = clientes.buscar(reserva.idDoCliente)?.paraExibicao()?.nome ?: CLIENTE_PADRAO
        val inicio = FORMATADOR_DIA_MES.format(dados.periodo.entrada)
        val fim = FORMATADOR_DIA_MES.format(dados.periodo.saida)
        return ItemDeReservaDoCalendario(
            id = dados.id,
            nomeDoCliente = nome,
            periodoTexto = "$inicio a $fim",
        )
    }

    private companion object {
        const val CLIENTE_PADRAO = "Cliente"
        val FORMATADOR_DIA_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")
    }
}
