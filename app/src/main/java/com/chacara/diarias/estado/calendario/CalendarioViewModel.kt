package com.chacara.diarias.estado.calendario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.servicos.CalendarioDoMes
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDoCalendario(
    val mesAtual: YearMonth,
    val dias: Map<LocalDate, SituacaoDoDia> = emptyMap(),
    val diaSelecionado: LocalDate? = null,
)

class CalendarioViewModel(
    private val calendarioDoMes: CalendarioDoMes,
    mesInicial: YearMonth = YearMonth.now(),
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDoCalendario(mesAtual = mesInicial))
    val estado: StateFlow<EstadoDoCalendario> = estadoInterno.asStateFlow()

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
        estadoInterno.update { it.copy(diaSelecionado = data) }
    }

    private fun trocarMes(novoMes: YearMonth) {
        estadoInterno.update { it.copy(mesAtual = novoMes) }
        observarMes(novoMes)
    }

    private fun observarMes(mes: YearMonth) {
        observacaoDoMes?.cancel()
        observacaoDoMes = viewModelScope.launch {
            calendarioDoMes.observar(mes).collect { diasDoMes ->
                estadoInterno.update { it.copy(dias = diasDoMes.paraExibicao()) }
            }
        }
    }
}
