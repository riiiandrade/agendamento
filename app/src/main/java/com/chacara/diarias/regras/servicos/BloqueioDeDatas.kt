package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.bloqueio.PermissaoDeBloqueio
import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class BloqueioDeDatas(
    private val reservas: RepositorioDeReservas,
    private val datasBloqueadas: RepositorioDeDatasBloqueadas,
) {
    fun observar(): Flow<DatasBloqueadas> = datasBloqueadas.observarTodas()

    /** Tudo ou nada: se algum dia já tem reserva, nenhum é bloqueado. */
    suspend fun bloquear(datas: List<LocalDate>, motivo: String?): ResultadoDaValidacao {
        val regraDeBloqueio = PermissaoDeBloqueio(reservas.listarTodas())
        val permissao = regraDeBloqueio.verificar(datas)
        if (!permissao.ehValida()) return permissao
        val motivoInformado = motivo?.takeIf { it.isNotBlank() }
        datas.forEach { datasBloqueadas.bloquear(DataBloqueada(it, motivoInformado)) }
        return ResultadoDaValidacao.Valida
    }

    suspend fun desbloquear(data: LocalDate) = datasBloqueadas.desbloquear(data)
}
