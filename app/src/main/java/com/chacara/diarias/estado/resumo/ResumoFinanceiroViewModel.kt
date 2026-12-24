package com.chacara.diarias.estado.resumo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.relatorio.DadosDoRelatorioMensal
import com.chacara.diarias.regras.relatorio.ResultadoDoRelatorioMensal
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.resumo.ResumoDoMes
import com.chacara.diarias.regras.servicos.ResumoFinanceiro
import com.chacara.diarias.regras.valores.Valor
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemDeReservaDoResumo(
    val id: Long,
    val nomeDoCliente: String,
    val valorTotal: Valor,
    val status: StatusDePagamento,
    val periodoTexto: String,
)

data class EstadoDoResumoFinanceiro(
    val mesAtual: YearMonth,
    val resumo: ResumoDoMes = ResumoDoMes(Valor.ZERO, Valor.ZERO, 0, 0),
    val reservasDoMes: List<ItemDeReservaDoResumo> = emptyList(),
    val gerandoRelatorio: Boolean = false,
    val erroRelatorio: String? = null,
)

class ResumoFinanceiroViewModel(
    private val resumoFinanceiro: ResumoFinanceiro,
    private val repositorioDeReservas: RepositorioDeReservas,
    private val repositorioDeClientes: RepositorioDeClientes,
    mesInicial: YearMonth = YearMonth.now(),
    private val acaoDeBuscarDadosDoRelatorio: suspend (Int, Int) -> ResultadoDoRelatorioMensal = { _, _ ->
        ResultadoDoRelatorioMensal.MesInvalido
    },
    private val acaoDeGerarECompartilharPdf: suspend (YearMonth, DadosDoRelatorioMensal) -> Unit = { _, _ -> },
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDoResumoFinanceiro(mesAtual = mesInicial))
    val estado: StateFlow<EstadoDoResumoFinanceiro> = estadoInterno.asStateFlow()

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

    fun gerarRelatorioDoMes() {
        val mes = estadoInterno.value.mesAtual
        estadoInterno.update { it.copy(gerandoRelatorio = true, erroRelatorio = null) }
        viewModelScope.launch {
            val resultado = acaoDeBuscarDadosDoRelatorio(mes.monthValue, mes.year)
            if (resultado !is ResultadoDoRelatorioMensal.RelatorioGerado) {
                estadoInterno.update {
                    it.copy(
                        gerandoRelatorio = false,
                        erroRelatorio = "Não foi possível gerar o relatório em PDF.",
                    )
                }
                return@launch
            }
            val compartilhado = runCatching { acaoDeGerarECompartilharPdf(mes, resultado.dados) }
            estadoInterno.update {
                it.copy(
                    gerandoRelatorio = false,
                    erroRelatorio = if (compartilhado.isFailure) "Não foi possível gerar o relatório em PDF." else null,
                )
            }
        }
    }

    private fun trocarMes(novoMes: YearMonth) {
        estadoInterno.update { it.copy(mesAtual = novoMes) }
        observarMes(novoMes)
    }

    private fun observarMes(mes: YearMonth) {
        observacaoDoMes?.cancel()
        observacaoDoMes = viewModelScope.launch {
            combine(
                resumoFinanceiro.observar(mes),
                repositorioDeReservas.observarTodas(),
                repositorioDeClientes.observarPorNome(""),
            ) { resumo, reservas, clientes ->
                estadoInterno.update { atual ->
                    atual.copy(
                        mesAtual = mes,
                        resumo = resumo,
                        reservasDoMes = montarItens(mes, reservas, clientes),
                    )
                }
            }.collect { }
        }
    }

    private fun montarItens(
        mes: YearMonth,
        reservas: Reservas,
        clientes: Clientes,
    ): List<ItemDeReservaDoResumo> =
        reservas.doMes(mes).map { montarItem(it, clientes) }

    private fun montarItem(reserva: Reserva, clientes: Clientes): ItemDeReservaDoResumo {
        val dados = reserva.paraExibicao()
        val nome = clientes.buscar(reserva.idDoCliente)?.paraExibicao()?.nome ?: CLIENTE_PADRAO
        val inicio = FORMATADOR_DATA.format(dados.periodo.entrada)
        val fim = FORMATADOR_DATA.format(dados.periodo.saida)
        return ItemDeReservaDoResumo(
            id = dados.id,
            nomeDoCliente = nome,
            valorTotal = dados.valorTotal,
            status = dados.status,
            periodoTexto = "$inicio - $fim",
        )
    }

    private companion object {
        const val CLIENTE_PADRAO = "Cliente"
        val FORMATADOR_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")
    }
}
