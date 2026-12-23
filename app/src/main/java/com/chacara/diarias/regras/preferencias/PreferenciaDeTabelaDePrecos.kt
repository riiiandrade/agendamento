package com.chacara.diarias.regras.preferencias

import com.chacara.diarias.regras.preco.TabelaDePrecos
import kotlinx.coroutines.flow.Flow

interface PreferenciaDeTabelaDePrecos {
    fun observar(): Flow<TabelaDePrecos>

    suspend fun salvar(tabela: TabelaDePrecos)
}
