package com.chacara.diarias.dados.repositorios

import com.chacara.diarias.dados.conversores.ConversorDeDataBloqueada
import com.chacara.diarias.dados.conversores.ConversorDeMomento
import com.chacara.diarias.dados.dao.DataBloqueadaDao
import com.chacara.diarias.dados.entidades.DataBloqueadaEntidade
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomRepositorioDeDatasBloqueadas(
    private val dao: DataBloqueadaDao,
    private val conversor: ConversorDeDataBloqueada,
    private val conversorDeMomento: ConversorDeMomento,
) : RepositorioDeDatasBloqueadas {
    override fun observarTodas(): Flow<DatasBloqueadas> = dao.observarTodas().map(::paraDatasBloqueadas)

    override suspend fun listarTodas(): DatasBloqueadas = paraDatasBloqueadas(dao.listarTodas())

    override suspend fun bloquear(dataBloqueada: DataBloqueada) =
        dao.bloquear(conversor.paraEntidade(dataBloqueada))

    override suspend fun desbloquear(data: LocalDate) =
        dao.desbloquear(conversorDeMomento.paraEpochDia(data))

    private fun paraDatasBloqueadas(entidades: List<DataBloqueadaEntidade>): DatasBloqueadas =
        DatasBloqueadas(entidades.map(conversor::paraDominio))
}
