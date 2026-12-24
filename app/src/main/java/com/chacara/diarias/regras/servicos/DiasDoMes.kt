package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.reservas.Reservas
import java.time.LocalDate
import java.time.YearMonth

class DiasDoMes(
    private val mes: YearMonth,
    reservas: Reservas,
    datasBloqueadas: DatasBloqueadas,
) {
    private val ocupacao = OcupacaoDosDias(reservas, datasBloqueadas)

    fun situacaoDe(data: LocalDate): SituacaoDoDia = ocupacao.situacaoDe(data)

    fun paraExibicao(): Map<LocalDate, SituacaoDoDia> =
        (1..mes.lengthOfMonth())
            .map { mes.atDay(it) }
            .associateWith { situacaoDe(it) }
}
