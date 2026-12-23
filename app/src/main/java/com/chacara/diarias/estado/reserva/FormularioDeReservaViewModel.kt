package com.chacara.diarias.estado.reserva

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.ResultadoDoAgendamento
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDoFormularioDeReserva(
    val idDaReservaEmEdicao: IdDaReserva = IdDaReserva.NOVA,
    val termoDeBuscaDoCliente: String = "",
    val clientesEncontrados: List<DadosDoCliente> = emptyList(),
    val clienteSelecionado: DadosDoCliente? = null,
    val dataEntrada: LocalDate = LocalDate.now(),
    val horaEntrada: LocalTime = LocalTime.of(14, 0),
    val dataSaida: LocalDate = LocalDate.now().plusDays(1),
    val horaSaida: LocalTime = LocalTime.of(12, 0),
    val valorTotalTexto: String = "",
    val valorCalculadoAutomaticamente: Boolean = true,
    val valorRecebidoTexto: String = "",
    val mensagemDeErro: String? = null,
    val salvaComSucesso: Boolean = false,
)

class FormularioDeReservaViewModel(
    private val agendamento: AgendamentoDeReservas,
    private val cadastroDeClientes: CadastroDeClientes,
    private val repositorioDeReservas: RepositorioDeReservas,
    private val repositorioDeClientes: RepositorioDeClientes,
    dataInicial: LocalDate = LocalDate.now(),
    idDaReserva: IdDaReserva = IdDaReserva.NOVA,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(
        EstadoDoFormularioDeReserva(
            idDaReservaEmEdicao = idDaReserva,
            dataEntrada = dataInicial,
            dataSaida = dataInicial.plusDays(1),
        ),
    )
    val estado: StateFlow<EstadoDoFormularioDeReserva> = estadoInterno.asStateFlow()

    private var buscaDeClientes: Job? = null
    private var reservaOriginal: Reserva? = null

    init {
        inicializar(idDaReserva)
    }

    fun atualizarBuscaDeCliente(termo: String) {
        estadoInterno.update { it.copy(termoDeBuscaDoCliente = termo, mensagemDeErro = null) }
        observarClientes(termo)
    }

    fun selecionarCliente(cliente: DadosDoCliente) {
        estadoInterno.update {
            it.copy(
                clienteSelecionado = cliente,
                termoDeBuscaDoCliente = cliente.nome,
                clientesEncontrados = emptyList(),
                mensagemDeErro = null,
            )
        }
    }

    fun selecionarClientePorId(id: IdDoCliente) {
        viewModelScope.launch {
            val cliente = repositorioDeClientes.buscarPorId(id) ?: return@launch
            selecionarCliente(cliente.paraExibicao())
        }
    }

    fun atualizarEntrada(data: LocalDate, hora: LocalTime) {
        estadoInterno.update { it.copy(dataEntrada = data, horaEntrada = hora, mensagemDeErro = null) }
        atualizarSugestaoDeValorSeAutomatico()
    }

    fun atualizarSaida(data: LocalDate, hora: LocalTime) {
        estadoInterno.update { it.copy(dataSaida = data, horaSaida = hora, mensagemDeErro = null) }
        atualizarSugestaoDeValorSeAutomatico()
    }

    fun atualizarValorTotalManual(texto: String) {
        estadoInterno.update {
            it.copy(
                valorTotalTexto = texto,
                valorCalculadoAutomaticamente = false,
                mensagemDeErro = null,
            )
        }
    }

    fun restaurarCalculoAutomatico() {
        estadoInterno.update { it.copy(valorCalculadoAutomaticamente = true, mensagemDeErro = null) }
        atualizarSugestaoDeValorSeAutomatico()
    }

    fun atualizarValorRecebido(texto: String) {
        estadoInterno.update { it.copy(valorRecebidoTexto = texto, mensagemDeErro = null) }
    }

    fun salvar() {
        val atual = estadoInterno.value
        val cliente = atual.clienteSelecionado
        if (cliente == null) {
            definirErro("Selecione ou cadastre um cliente.")
            return
        }
        val periodo = criarPeriodo(atual) ?: return
        val valorTotal = lerValorObrigatorio(atual.valorTotalTexto) ?: return
        val valorRecebido = lerValorOpcional(atual.valorRecebidoTexto) ?: return
        gravarReserva(atual.idDaReservaEmEdicao, IdDoCliente(cliente.id), periodo, valorTotal, valorRecebido.valor)
    }

    private fun inicializar(idDaReserva: IdDaReserva) {
        if (idDaReserva == IdDaReserva.NOVA) {
            atualizarSugestaoDeValorSeAutomatico()
            return
        }
        carregarReservaExistente(idDaReserva)
    }

    private fun carregarReservaExistente(idDaReserva: IdDaReserva) {
        viewModelScope.launch {
            val reserva = repositorioDeReservas.buscarPorId(idDaReserva) ?: return@launch
            reservaOriginal = reserva
            val dados = reserva.paraExibicao()
            val cliente = repositorioDeClientes.buscarPorId(reserva.idDoCliente)?.paraExibicao()
            estadoInterno.update {
                it.copy(
                    idDaReservaEmEdicao = idDaReserva,
                    clienteSelecionado = cliente,
                    termoDeBuscaDoCliente = cliente?.nome.orEmpty(),
                    dataEntrada = dados.periodo.entrada.toLocalDate(),
                    horaEntrada = dados.periodo.entrada.toLocalTime(),
                    dataSaida = dados.periodo.saida.toLocalDate(),
                    horaSaida = dados.periodo.saida.toLocalTime(),
                    valorTotalTexto = dados.valorTotal.emTextoDeReais(),
                    valorCalculadoAutomaticamente = false,
                    valorRecebidoTexto = dados.valorRecebido?.emTextoDeReais().orEmpty(),
                )
            }
        }
    }

    private fun observarClientes(termo: String) {
        buscaDeClientes?.cancel()
        if (termo.isBlank()) {
            estadoInterno.update { it.copy(clientesEncontrados = emptyList()) }
            return
        }
        buscaDeClientes = viewModelScope.launch {
            cadastroDeClientes.buscarPorNome(termo).collect { clientes ->
                estadoInterno.update { it.copy(clientesEncontrados = clientes.map { item -> item.paraExibicao() }) }
            }
        }
    }

    private fun atualizarSugestaoDeValorSeAutomatico() {
        val atual = estadoInterno.value
        if (!atual.valorCalculadoAutomaticamente) return
        val entrada = LocalDateTime.of(atual.dataEntrada, atual.horaEntrada)
        val saida = LocalDateTime.of(atual.dataSaida, atual.horaSaida)
        if (!saida.isAfter(entrada)) return
        viewModelScope.launch {
            val sugerido = agendamento.sugerirValor(Periodo(entrada, saida))
            estadoInterno.update { it.copy(valorTotalTexto = sugerido.emTextoDeReais()) }
        }
    }

    private fun gravarReserva(
        id: IdDaReserva,
        idDoCliente: IdDoCliente,
        periodo: Periodo,
        total: Valor,
        recebido: Valor?,
    ) {
        viewModelScope.launch {
            val reserva = montarReservaParaSalvar(id, idDoCliente, periodo, total, recebido)
            aplicarResultado(agendamento.salvar(reserva))
        }
    }

    private fun montarReservaParaSalvar(
        id: IdDaReserva,
        idDoCliente: IdDoCliente,
        periodo: Periodo,
        total: Valor,
        recebido: Valor?,
    ): Reserva {
        val existente = reservaOriginal
        if (existente != null && existente.idDoCliente == idDoCliente) {
            return existente.comPeriodoEValores(periodo, total, recebido)
        }
        return Reserva.nova(idDoCliente, periodo, total, recebido).comId(id)
    }

    private fun aplicarResultado(resultado: ResultadoDoAgendamento) {
        when (resultado) {
            is ResultadoDoAgendamento.Salva -> estadoInterno.update {
                it.copy(salvaComSucesso = true, mensagemDeErro = null)
            }
            is ResultadoDoAgendamento.Recusada -> definirErro(mensagemDeValidacao(resultado.motivo))
            ResultadoDoAgendamento.ReservaInexistente -> definirErro("Reserva não encontrada.")
        }
    }

    private fun mensagemDeValidacao(motivo: ResultadoDaValidacao): String = when (motivo) {
        ResultadoDaValidacao.ConflitoComReserva -> "O período conflita com outra reserva."
        ResultadoDaValidacao.DiaBloqueado -> "O período inclui um dia bloqueado."
        ResultadoDaValidacao.DiaComReserva -> "O dia já possui reserva."
        ResultadoDaValidacao.Valida -> ""
    }

    private fun criarPeriodo(estado: EstadoDoFormularioDeReserva): Periodo? {
        val entrada = LocalDateTime.of(estado.dataEntrada, estado.horaEntrada)
        val saida = LocalDateTime.of(estado.dataSaida, estado.horaSaida)
        return runCatching { Periodo(entrada, saida) }
            .onFailure { definirErro("A saída deve ser depois da entrada.") }
            .getOrNull()
    }

    private fun lerValorObrigatorio(texto: String): Valor? =
        runCatching { Valor.deReais(texto) }
            .onFailure { definirErro("Informe um valor total válido.") }
            .getOrNull()

    private fun lerValorOpcional(texto: String): ValorOpcional? {
        if (texto.isBlank()) return ValorOpcional(null)
        val valor = runCatching { Valor.deReais(texto) }
            .onFailure { definirErro("Informe um valor recebido válido.") }
            .getOrNull() ?: return null
        return ValorOpcional(valor)
    }

    private fun definirErro(mensagem: String) {
        estadoInterno.update { it.copy(mensagemDeErro = mensagem) }
    }

    private data class ValorOpcional(val valor: Valor?)
}
