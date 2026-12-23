package com.chacara.diarias.regras.resumo

import com.chacara.diarias.regras.valores.Valor

data class ResumoDoMes(
    val totalRecebido: Valor,
    val saldoAReceber: Valor,
    val diasAlugados: Int,
    val reservasSemInformacao: Int,
)
