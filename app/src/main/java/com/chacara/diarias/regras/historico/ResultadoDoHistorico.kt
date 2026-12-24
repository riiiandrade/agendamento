package com.chacara.diarias.regras.historico

sealed interface ResultadoDoHistorico {
    data class HistoricoEncontrado(val historico: HistoricoDoCliente) : ResultadoDoHistorico // EXC-016

    data object ClienteInexistente : ResultadoDoHistorico
}
