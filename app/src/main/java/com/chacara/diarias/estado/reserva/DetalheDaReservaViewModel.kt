package com.chacara.diarias.estado.reserva

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.DadosDaReserva
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.valores.Valor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDoDetalheDaReserva(
    val reserva: DadosDaReserva? = null,
    val cliente: DadosDoCliente? = null,
    val excluida: Boolean = false,
    val exibindoDialogoDePagamento: Boolean = false,
    val valorDoPagamentoTexto: String = "",
    val mensagemDeErro: String? = null,
)

class DetalheDaReservaViewModel(
    private val idDaReserva: IdDaReserva,
    private val repositorioDeReservas: RepositorioDeReservas,
    private val repositorioDeClientes: RepositorioDeClientes,
    private val agendamento: AgendamentoDeReservas,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDoDetalheDaReserva())
    val estado: StateFlow<EstadoDoDetalheDaReserva> = estadoInterno.asStateFlow()

    init {
        observarReserva()
    }

    fun abrirRegistroDePagamento() {
        estadoInterno.update {
            it.copy(
                exibindoDialogoDePagamento = true,
                valorDoPagamentoTexto = "",
                mensagemDeErro = null,
            )
        }
    }

    fun fecharRegistroDePagamento() {
        estadoInterno.update {
            it.copy(exibindoDialogoDePagamento = false, mensagemDeErro = null)
        }
    }

    fun atualizarValorDoPagamento(texto: String) {
        estadoInterno.update { it.copy(valorDoPagamentoTexto = texto, mensagemDeErro = null) }
    }

    fun confirmarPagamento() {
        val valor = runCatching { Valor.deReais(estadoInterno.value.valorDoPagamentoTexto) }
            .onFailure { definirErro("Informe um valor válido.") }
            .getOrNull() ?: return
        viewModelScope.launch {
            agendamento.registrarPagamento(idDaReserva, valor)
            fecharRegistroDePagamento()
        }
    }

    fun excluir() {
        viewModelScope.launch {
            agendamento.excluir(idDaReserva)
            estadoInterno.update { it.copy(excluida = true) }
        }
    }

    private fun observarReserva() {
        viewModelScope.launch {
            combine(
                repositorioDeReservas.observarTodas(),
                repositorioDeClientes.observarPorNome(""),
            ) { reservas, clientes ->
                atualizarDados(reservas, clientes)
            }.collect { }
        }
    }

    private fun atualizarDados(reservas: Reservas, clientes: Clientes) {
        val reserva = reservas.buscar(idDaReserva)
        val cliente = reserva?.let { clientes.buscar(it.idDoCliente)?.paraExibicao() }
        estadoInterno.update {
            it.copy(
                reserva = reserva?.paraExibicao(),
                cliente = cliente,
            )
        }
    }

    private fun definirErro(mensagem: String) {
        estadoInterno.update { it.copy(mensagemDeErro = mensagem) }
    }
}
