package com.chacara.diarias.estado.configuracoes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.backup.ResultadoDaImportacao
import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.regras.mensagens.ResultadoDaMensagemPadrao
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
    val exibindoConfirmacaoDeImportacao: Boolean = false,
    val mensagemPadraoWhatsApp: String = "",
    val erroMensagemWhatsApp: String? = null,
)

class ConfiguracoesViewModel(
    private val preferenciaDeAntecedencia: PreferenciaDeAntecedenciaDoLembrete,
    private val preferenciaDeBloqueio: PreferenciaDeBloqueioAoAbrir,
    private val preferenciaDeTabela: PreferenciaDeTabelaDePrecos,
    private val agendamento: AgendamentoDeReservas,
    private val acaoDeExportarBackup: suspend () -> Unit,
    private val acaoDeImportarBackup: suspend (String) -> ResultadoDaImportacao = {
        ResultadoDaImportacao.FalhaAoRestaurar
    },
    private val acaoDeLerMensagemWhatsApp: suspend () -> String = { "" },
    private val acaoDeSalvarMensagemWhatsApp: suspend (String) -> ResultadoDaMensagemPadrao = {
        ResultadoDaMensagemPadrao.MensagemSalva
    },
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDasConfiguracoes())
    val estado: StateFlow<EstadoDasConfiguracoes> = estadoInterno.asStateFlow()

    private var conteudoDeBackupPendente: String? = null

    init {
        observarPreferencias()
        carregarMensagemPadraoWhatsApp()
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

    fun solicitarConfirmacaoDeImportacao(conteudo: String) {
        conteudoDeBackupPendente = conteudo
        estadoInterno.update {
            it.copy(
                exibindoConfirmacaoDeImportacao = true,
                mensagemDeFeedback = null,
                mensagemDeErro = null,
            )
        }
    }

    fun cancelarImportacao() {
        conteudoDeBackupPendente = null
        estadoInterno.update { it.copy(exibindoConfirmacaoDeImportacao = false) }
    }

    fun registrarErroDeLeituraDoBackup() {
        conteudoDeBackupPendente = null
        estadoInterno.update {
            it.copy(
                exibindoConfirmacaoDeImportacao = false,
                mensagemDeFeedback = null,
                mensagemDeErro = "Não foi possível ler o arquivo selecionado.",
            )
        }
    }

    fun confirmarImportacao() {
        val conteudo = conteudoDeBackupPendente ?: return
        conteudoDeBackupPendente = null
        estadoInterno.update { it.copy(exibindoConfirmacaoDeImportacao = false) }
        viewModelScope.launch {
            val resultado = runCatching { acaoDeImportarBackup(conteudo) }
                .getOrDefault(ResultadoDaImportacao.FalhaAoRestaurar)
            aplicarResultadoDaImportacao(resultado)
        }
    }

    fun atualizarMensagemWhatsApp(texto: String) {
        estadoInterno.update {
            it.copy(mensagemPadraoWhatsApp = texto, erroMensagemWhatsApp = null)
        }
    }

    fun salvarMensagemWhatsApp() {
        val texto = estadoInterno.value.mensagemPadraoWhatsApp
        viewModelScope.launch {
            aplicarResultadoDaMensagemWhatsApp(acaoDeSalvarMensagemWhatsApp(texto))
        }
    }

    private fun carregarMensagemPadraoWhatsApp() {
        viewModelScope.launch {
            val mensagemAtual = acaoDeLerMensagemWhatsApp()
            estadoInterno.update { it.copy(mensagemPadraoWhatsApp = mensagemAtual) }
        }
    }

    private fun aplicarResultadoDaMensagemWhatsApp(resultado: ResultadoDaMensagemPadrao) {
        when (resultado) {
            ResultadoDaMensagemPadrao.MensagemSalva -> estadoInterno.update {
                it.copy(
                    erroMensagemWhatsApp = null,
                    mensagemDeFeedback = "Mensagem salva.",
                    mensagemDeErro = null,
                )
            }
            ResultadoDaMensagemPadrao.TextoVazio -> estadoInterno.update {
                it.copy(erroMensagemWhatsApp = "Escreva uma mensagem antes de salvar.")
            }
        }
    }

    private fun aplicarResultadoDaImportacao(resultado: ResultadoDaImportacao) {
        when (resultado) {
            ResultadoDaImportacao.Importado -> definirFeedback("Backup importado com sucesso.")
            ResultadoDaImportacao.ArquivoInvalido -> definirErro("Arquivo de backup inválido.")
            ResultadoDaImportacao.VersaoNaoSuportada -> definirErro("Versão de backup não suportada.")
            ResultadoDaImportacao.FalhaAoRestaurar -> definirErro("Não foi possível importar o backup.")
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
