package com.chacara.diarias.regras.preco

import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

class PrecoPorDiaria(private val tabela: TabelaDePrecos) : RegraDePreco {
    override fun valorDe(periodo: Periodo): Valor {
        val diarias = periodo.diariasCobradas()
        return diarias.fold(Valor.ZERO) { total, dia -> total + tabela.valorDoDia(dia) }
    }
}
