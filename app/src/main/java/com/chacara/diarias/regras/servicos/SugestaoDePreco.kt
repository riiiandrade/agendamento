package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.preco.PrecoPorDiaria
import com.chacara.diarias.regras.preferencias.PreferenciaDeTabelaDePrecos
import com.chacara.diarias.regras.preferencias.valorAtual
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

class SugestaoDePreco(private val preferencia: PreferenciaDeTabelaDePrecos) {
    suspend fun sugerir(periodo: Periodo): Valor {
        val tabela = valorAtual(preferencia.observar())
        val regraDePreco = PrecoPorDiaria(tabela)
        return regraDePreco.valorDe(periodo)
    }
}
