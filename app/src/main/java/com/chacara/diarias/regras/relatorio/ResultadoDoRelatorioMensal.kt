package com.chacara.diarias.regras.relatorio

sealed interface ResultadoDoRelatorioMensal {
    data class RelatorioGerado(val dados: DadosDoRelatorioMensal) : ResultadoDoRelatorioMensal // EXC-021

    data object MesInvalido : ResultadoDoRelatorioMensal
}
