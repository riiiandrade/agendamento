package com.chacara.diarias.regras.bloqueio

import com.chacara.diarias.regras.valores.Periodo
import java.time.LocalDate

/** Coleção de primeira classe de datas bloqueadas. */
class DatasBloqueadas(private val itens: List<DataBloqueada>) {

    fun contem(data: LocalDate): Boolean = itens.any { it.data == data }

    fun bloqueia(periodo: Periodo): Boolean {
        val diasOcupados = periodo.diasOcupados()
        return diasOcupados.any { contem(it) }
    }

    fun paraExibicao(): List<DataBloqueada> = itens.toList()
}
