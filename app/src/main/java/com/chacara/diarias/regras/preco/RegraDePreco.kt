package com.chacara.diarias.regras.preco

import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

interface RegraDePreco {
    fun valorDe(periodo: Periodo): Valor
}
