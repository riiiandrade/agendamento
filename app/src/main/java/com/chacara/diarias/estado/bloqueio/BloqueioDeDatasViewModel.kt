package com.chacara.diarias.estado.bloqueio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.servicos.BloqueioDeDatas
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

data class EstadoDoBloqueioDeDatas(
    val mesAtual: YearMonth,
    val diasDoMes: Map<LocalDate, SituacaoDoDia> = emptyMap(),
    val datasSelecionadas: Set<LocalDate> = emptySet(),
    val motivo: String = "",
    val mensagemDeErro: String? = null,
    val bloqueioSalvo: Boolean = false,
)

class BloqueioDeDatasViewModel(
    private val bloqueioDeDatas: BloqueioDeDatas,
    private val calendarioDoMes: CalendarioDoMes,
    mesInicial: YearMonth = YearMonth.now(),
    dataInicial: LocalDate? = null,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(
        EstadoDoBloqueioDeDatas(
            mesAtual = mesInicial,
            datasSelecionadas = dataInicial?.let { setOf(it) }.orEmpty(),
        ),
    )
    val estado: StateFlow<EstadoDoBloqueioDeDatas> = estadoInterno.asStateFlow()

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

    fun alternarSelecaoDaData(data: LocalDate) {
        estadoInterno.update { atual ->
            val novaSelecao = alternarEm(atual.datasSelecionadas, data)
            atual.copy(datasSelecionadas = novaSelecao, mensagemDeErro = null)
        }
    }

    fun atualizarMotivo(texto: String) {
        estadoInterno.update { it.copy(motivo = texto, mensagemDeErro = null) }
    }

    fun confirmarBloqueio() {
        val atual = estadoInterno.value
        if (atual.datasSelecionadas.isEmpty()) {
            estadoInterno.update { it.copy(mensagemDeErro = "Selecione ao menos uma data para bloquear.") }
            return
        }
        viewModelScope.launch {
            val resultado = bloqueioDeDatas.bloquear(atual.datasSelecionadas.sorted(), atual.motivo)
            aplicarResultado(resultado)
        }
    }

    private fun alternarEm(selecionadas: Set<LocalDate>, data: LocalDate): Set<LocalDate> {
        if (data in selecionadas) return selecionadas - data
        return selecionadas + data
    }

    private fun aplicarResultado(resultado: ResultadoDaValidacao) {
        if (resultado.ehValida()) {
            estadoInterno.update { it.copy(bloqueioSalvo = true, mensagemDeErro = null) }
            return
        }
        estadoInterno.update {
            it.copy(mensagemDeErro = "Não é possível bloquear um dia que já possui reserva.")
        }
    }

    private fun trocarMes(novoMes: YearMonth) {
        estadoInterno.update { it.copy(mesAtual = novoMes) }
        observarMes(novoMes)
    }

    private fun observarMes(mes: YearMonth) {
        observacaoDoMes?.cancel()
        observacaoDoMes = viewModelScope.launch {
            calendarioDoMes.observar(mes).collect { dias ->
                estadoInterno.update { it.copy(diasDoMes = dias.paraExibicao()) }
            }
        }
    }
}
