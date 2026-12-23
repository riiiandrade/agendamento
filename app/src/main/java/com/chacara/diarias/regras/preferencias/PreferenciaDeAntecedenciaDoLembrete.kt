package com.chacara.diarias.regras.preferencias

import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
import kotlinx.coroutines.flow.Flow

interface PreferenciaDeAntecedenciaDoLembrete {
    fun observar(): Flow<AntecedenciaDoLembrete>

    suspend fun salvar(antecedencia: AntecedenciaDoLembrete)
}
