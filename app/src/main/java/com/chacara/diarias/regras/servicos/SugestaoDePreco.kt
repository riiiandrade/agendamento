package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.preco.PrecoPorDiaria
import com.chacara.diarias.regras.preferencias.PreferenciaDeTabelaDePrecos
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import kotlinx.coroutines.flow.first

class SugestaoDePreco(private val preferencia: PreferenciaDeTabelaDePrecos) {
    suspend fun sugerir(periodo: Periodo): Valor {
        val tabela = preferencia.observar().first()
        return PrecoPorDiaria(tabela).valorDe(periodo)
    }
}
