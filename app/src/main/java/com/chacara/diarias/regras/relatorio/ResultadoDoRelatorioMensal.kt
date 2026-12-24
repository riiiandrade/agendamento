package com.chacara.diarias.regras.relatorio

sealed interface ResultadoDoRelatorioMensal {
    data class RelatorioGerado(val dados: DadosDoRelatorioMensal) : ResultadoDoRelatorioMensal

    data object MesInvalido : ResultadoDoRelatorioMensal
}
