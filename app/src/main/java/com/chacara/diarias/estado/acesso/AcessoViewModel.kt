package com.chacara.diarias.estado.acesso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chacara.diarias.acesso.SessaoDeAcesso
import com.chacara.diarias.regras.acesso.PoliticaDeAcesso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SituacaoDeAcesso { VERIFICANDO, BLOQUEADO, LIBERADO }

data class EstadoDeAcesso(
    val situacao: SituacaoDeAcesso = SituacaoDeAcesso.VERIFICANDO,
    val deveSolicitarAutenticacao: Boolean = false,
    val falhouAutenticacao: Boolean = false,
)

class AcessoViewModel(
    private val obterPolitica: suspend () -> PoliticaDeAcesso,
    private val sessao: SessaoDeAcesso,
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoDeAcesso())
    val estado: StateFlow<EstadoDeAcesso> = estadoInterno.asStateFlow()

    init {
        verificarAcesso()
    }

    fun marcarSolicitacaoIniciada() {
        estadoInterno.update { it.copy(deveSolicitarAutenticacao = false) }
    }

    fun registrarLiberacao() {
        sessao.marcarComoAutenticada()
        estadoInterno.value = EstadoDeAcesso(situacao = SituacaoDeAcesso.LIBERADO)
    }

    fun registrarFalha() {
        estadoInterno.update {
            it.copy(
                situacao = SituacaoDeAcesso.BLOQUEADO,
                deveSolicitarAutenticacao = false,
                falhouAutenticacao = true,
            )
        }
    }

    fun tentarNovamente() {
        estadoInterno.update {
            it.copy(
                deveSolicitarAutenticacao = true,
                falhouAutenticacao = false,
            )
        }
    }

    private fun verificarAcesso() {
        viewModelScope.launch {
            val politica = obterPolitica()
            if (!politica.precisaAutenticar(sessao.estaAutenticada())) {
                estadoInterno.value = EstadoDeAcesso(situacao = SituacaoDeAcesso.LIBERADO)
                return@launch
            }
            estadoInterno.value = EstadoDeAcesso(
                situacao = SituacaoDeAcesso.BLOQUEADO,
                deveSolicitarAutenticacao = true,
            )
        }
    }
}
