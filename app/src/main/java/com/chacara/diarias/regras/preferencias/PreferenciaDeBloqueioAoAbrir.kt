package com.chacara.diarias.regras.preferencias

import kotlinx.coroutines.flow.Flow

interface PreferenciaDeBloqueioAoAbrir {
    /** Padrão: ativado. */
    fun observar(): Flow<Boolean>

    suspend fun salvar(ativado: Boolean)
}
