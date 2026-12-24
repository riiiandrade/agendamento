package com.chacara.diarias.regras.resumo

import com.chacara.diarias.regras.valores.Valor

data class ResumoDoMes( // EXC-025
    val totalRecebido: Valor,
    val saldoAReceber: Valor,
    val diasAlugados: Int,
    val reservasSemInformacao: Int,
)
