package com.chacara.diarias.regras.preco

import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

/** Valor informado pelo usuário, que prevalece sobre a tabela. */
class PrecoManual(private val valor: Valor) : RegraDePreco {
    override fun valorDe(periodo: Periodo): Valor = valor
}
