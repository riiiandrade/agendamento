package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.reservas.Reservas
import java.time.LocalDate
import java.time.YearMonth

class DiasDoMes(
    private val mes: YearMonth,
    private val reservas: Reservas,
    private val datasBloqueadas: DatasBloqueadas,
) {
    fun situacaoDe(data: LocalDate): SituacaoDoDia {
        if (reservas.temReservaNoDia(data)) return SituacaoDoDia.RESERVADO
        if (datasBloqueadas.contem(data)) return SituacaoDoDia.BLOQUEADO
        return SituacaoDoDia.LIVRE
    }

    fun paraExibicao(): Map<LocalDate, SituacaoDoDia> =
        (1..mes.lengthOfMonth())
            .map { mes.atDay(it) }
            .associateWith { situacaoDe(it) }
}
