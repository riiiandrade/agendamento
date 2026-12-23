package com.chacara.diarias.estado.configuracoes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.regras.preco.TabelaDePrecos
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import com.chacara.diarias.regras.preferencias.PreferenciaDeBloqueioAoAbrir
import com.chacara.diarias.regras.preferencias.PreferenciaDeTabelaDePrecos
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.valores.Valor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDasConfiguracoes(
    val antecedencia: AntecedenciaDoLembrete = NoDiaDaEntrada,
    val horasAntesTexto: String = "2",
    val bloqueioAoAbrir: Boolean = true,
    val valorDiaDeSemanaTexto: String = "",
    val valorFimDeSemanaTexto: String = "",
    val mensagemDeFeedback: String? = null,
    val mensagemDeErro: String? = null,
)

class ConfiguracoesViewModel(
    private val preferenciaDeAntecedencia: PreferenciaDeAntecedenciaDoLembrete,
    private val preferenciaDeBloqueio: PreferenciaDeBloqueioAoAbrir,
    private val preferenciaDeTabela: PreferenciaDeTabelaDePrecos,
    private val agendamento: AgendamentoDeReservas,
    private val acaoDeExportarBackup: suspend () -> Unit,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDasConfiguracoes())
    val estado: StateFlow<EstadoDasConfiguracoes> = estadoInterno.asStateFlow()

    init {
        observarPreferencias()
    }

    fun selecionarNoDiaDaEntrada() {
        salvarAntecedencia(NoDiaDaEntrada)
    }

    fun salvarHorasAntes(horasTexto: String) {
        estadoInterno.update { it.copy(horasAntesTexto = horasTexto, mensagemDeErro = null) }
        val horas = horasTexto.trim().toIntOrNull()
        val antecedencia = runCatching { HorasAntes(horas ?: 0) }
            .onFailure { definirErro("Informe entre 1 e 48 horas.") }
            .getOrNull() ?: return
        salvarAntecedencia(antecedencia)
    }

    fun alternarBloqueioAoAbrir(ativado: Boolean) {
        viewModelScope.launch {
            preferenciaDeBloqueio.salvar(ativado)
        }
    }

    fun atualizarValorDiaDeSemana(texto: String) {
        estadoInterno.update { it.copy(valorDiaDeSemanaTexto = texto, mensagemDeErro = null) }
    }

    fun atualizarValorFimDeSemana(texto: String) {
        estadoInterno.update { it.copy(valorFimDeSemanaTexto = texto, mensagemDeErro = null) }
    }

    fun salvarTabelaDePrecos() {
        val atual = estadoInterno.value
        val valorSemana = lerValor(atual.valorDiaDeSemanaTexto) ?: return
        val valorFimDeSemana = lerValor(atual.valorFimDeSemanaTexto) ?: return
        viewModelScope.launch {
            preferenciaDeTabela.salvar(TabelaDePrecos(valorSemana, valorFimDeSemana))
            definirFeedback("Tabela de preços atualizada.")
        }
    }

    fun exportarBackup() {
        viewModelScope.launch {
            runCatching { acaoDeExportarBackup() }
                .onSuccess { definirFeedback("Backup pronto para compartilhar.") }
                .onFailure { definirErro("Não foi possível exportar o backup.") }
        }
    }

    private fun observarPreferencias() {
        viewModelScope.launch {
            combine(
                preferenciaDeAntecedencia.observar(),
                preferenciaDeBloqueio.observar(),
                preferenciaDeTabela.observar(),
            ) { antecedencia, bloqueio, tabela ->
                atualizarPreferencias(antecedencia, bloqueio, tabela)
            }.collect { }
        }
    }

    private fun atualizarPreferencias(
        antecedencia: AntecedenciaDoLembrete,
        bloqueio: Boolean,
        tabela: TabelaDePrecos,
    ) {
        val horas = textoDeHoras(antecedencia)
        estadoInterno.update {
            it.copy(
                antecedencia = antecedencia,
                horasAntesTexto = horas,
                bloqueioAoAbrir = bloqueio,
                valorDiaDeSemanaTexto = tabela.valorDoDiaDeSemana().emTextoDeReais(),
                valorFimDeSemanaTexto = tabela.valorDoFimDeSemana().emTextoDeReais(),
            )
        }
    }

    private fun textoDeHoras(antecedencia: AntecedenciaDoLembrete): String {
        if (antecedencia.emHoras() > 0) return antecedencia.emHoras().toString()
        return estadoInterno.value.horasAntesTexto
    }

    private fun salvarAntecedencia(antecedencia: AntecedenciaDoLembrete) {
        viewModelScope.launch {
            preferenciaDeAntecedencia.salvar(antecedencia)
            agendamento.reagendarLembretes()
            definirFeedback("Antecedência do lembrete salva.")
        }
    }

    private fun lerValor(texto: String): Valor? =
        runCatching { Valor.deReais(texto) }
            .onFailure { definirErro("Informe valores válidos para a tabela de preços.") }
            .getOrNull()

    private fun definirFeedback(mensagem: String) {
        estadoInterno.update { it.copy(mensagemDeFeedback = mensagem, mensagemDeErro = null) }
    }

    private fun definirErro(mensagem: String) {
        estadoInterno.update { it.copy(mensagemDeErro = mensagem, mensagemDeFeedback = null) }
    }
}
