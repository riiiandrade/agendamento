package com.chacara.diarias.dados.conversores

import com.chacara.diarias.dados.entidades.DataBloqueadaEntidade
import com.chacara.diarias.regras.bloqueio.DataBloqueada

class ConversorDeDataBloqueada(private val conversorDeMomento: ConversorDeMomento) {
    fun paraEntidade(dataBloqueada: DataBloqueada): DataBloqueadaEntidade = DataBloqueadaEntidade(
        id = 0,
        data = conversorDeMomento.paraEpochDia(dataBloqueada.data),
        motivo = dataBloqueada.motivo,
    )

    fun paraDominio(entidade: DataBloqueadaEntidade): DataBloqueada =
        DataBloqueada(conversorDeMomento.paraData(entidade.data), entidade.motivo)
}
