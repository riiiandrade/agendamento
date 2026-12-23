package com.chacara.diarias.regras.repositorios

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface RepositorioDeDatasBloqueadas {
    fun observarTodas(): Flow<DatasBloqueadas>

    suspend fun listarTodas(): DatasBloqueadas

    /** A data é única: bloquear de novo substitui o motivo. */
    suspend fun bloquear(dataBloqueada: DataBloqueada)

    suspend fun desbloquear(data: LocalDate)
}
