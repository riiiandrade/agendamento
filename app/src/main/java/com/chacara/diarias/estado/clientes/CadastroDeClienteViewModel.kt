package com.chacara.diarias.estado.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.ResultadoDaExclusaoDeCliente
import com.chacara.diarias.regras.clientes.ResultadoDoCadastro
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDoCadastroDeCliente(
    val idEmEdicao: IdDoCliente = IdDoCliente.NOVO,
    val nome: String = "",
    val telefone: String = "",
    val cpf: String = "",
    val mensagemDeErro: String? = null,
    val clienteSalvoId: IdDoCliente? = null,
    val exibindoConfirmacaoDeExclusao: Boolean = false,
    val clienteExcluido: Boolean = false,
)

class CadastroDeClienteViewModel(
    private val cadastroDeClientes: CadastroDeClientes,
    private val repositorioDeClientes: RepositorioDeClientes,
    idDoCliente: IdDoCliente = IdDoCliente.NOVO,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDoCadastroDeCliente(idEmEdicao = idDoCliente))
    val estado: StateFlow<EstadoDoCadastroDeCliente> = estadoInterno.asStateFlow()

    init {
        carregarClienteSeEdicao(idDoCliente)
    }

    fun atualizarNome(texto: String) {
        estadoInterno.update { it.copy(nome = texto, mensagemDeErro = null) }
    }

    fun atualizarTelefone(texto: String) {
        estadoInterno.update { it.copy(telefone = texto, mensagemDeErro = null) }
    }

    fun atualizarCpf(texto: String) {
        estadoInterno.update { it.copy(cpf = texto, mensagemDeErro = null) }
    }

    fun salvar() {
        val atual = estadoInterno.value
        viewModelScope.launch {
            val resultado = executarGravacao(atual)
            aplicarResultado(resultado)
        }
    }

    fun solicitarExclusao() {
        if (estadoInterno.value.idEmEdicao == IdDoCliente.NOVO) return
        estadoInterno.update {
            it.copy(exibindoConfirmacaoDeExclusao = true, mensagemDeErro = null)
        }
    }

    fun cancelarExclusao() {
        estadoInterno.update { it.copy(exibindoConfirmacaoDeExclusao = false) }
    }

    fun confirmarExclusao() {
        val id = estadoInterno.value.idEmEdicao
        if (id == IdDoCliente.NOVO) return
        viewModelScope.launch {
            aplicarResultadoDaExclusao(cadastroDeClientes.excluir(id))
        }
    }

    private fun carregarClienteSeEdicao(idDoCliente: IdDoCliente) {
        if (idDoCliente == IdDoCliente.NOVO) return
        viewModelScope.launch {
            val dados = repositorioDeClientes.buscarPorId(idDoCliente)?.paraExibicao() ?: return@launch
            estadoInterno.update {
                it.copy(
                    nome = dados.nome,
                    telefone = dados.telefone,
                    cpf = dados.cpf.orEmpty(),
                )
            }
        }
    }

    private suspend fun executarGravacao(atual: EstadoDoCadastroDeCliente): ResultadoDoCadastro {
        val cpfInformado = atual.cpf.takeIf { it.isNotBlank() }
        if (atual.idEmEdicao == IdDoCliente.NOVO) {
            return cadastroDeClientes.cadastrar(atual.nome, atual.telefone, cpfInformado)
        }
        return cadastroDeClientes.editar(atual.idEmEdicao, atual.nome, atual.telefone, cpfInformado)
    }

    private fun aplicarResultado(resultado: ResultadoDoCadastro) {
        when (resultado) {
            is ResultadoDoCadastro.Cadastrado -> estadoInterno.update {
                it.copy(clienteSalvoId = resultado.id, mensagemDeErro = null)
            }
            is ResultadoDoCadastro.DadosInvalidos -> estadoInterno.update {
                it.copy(mensagemDeErro = resultado.motivo)
            }
            ResultadoDoCadastro.ClienteInexistente -> estadoInterno.update {
                it.copy(mensagemDeErro = "Cliente não encontrado.")
            }
        }
    }

    private fun aplicarResultadoDaExclusao(resultado: ResultadoDaExclusaoDeCliente) {
        when (resultado) {
            ResultadoDaExclusaoDeCliente.Excluido -> estadoInterno.update {
                it.copy(
                    exibindoConfirmacaoDeExclusao = false,
                    clienteExcluido = true,
                    mensagemDeErro = null,
                )
            }
            ResultadoDaExclusaoDeCliente.ClienteComReservas -> estadoInterno.update {
                it.copy(
                    exibindoConfirmacaoDeExclusao = false,
                    mensagemDeErro = "Este cliente tem reservas e não pode ser excluído",
                )
            }
            ResultadoDaExclusaoDeCliente.ClienteInexistente -> estadoInterno.update {
                it.copy(
                    exibindoConfirmacaoDeExclusao = false,
                    mensagemDeErro = "Cliente não encontrado.",
                )
            }
        }
    }
}
