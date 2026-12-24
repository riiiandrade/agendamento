package com.chacara.diarias.regras.historico

sealed interface ResultadoDoHistorico {
    data class HistoricoEncontrado(val historico: HistoricoDoCliente) : ResultadoDoHistorico

    data object ClienteInexistente : ResultadoDoHistorico
}
