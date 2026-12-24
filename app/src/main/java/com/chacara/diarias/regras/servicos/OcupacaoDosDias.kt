package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.reservas.Reservas
import java.time.LocalDate

/** A reserva prevalece sobre o bloqueio. */
internal class OcupacaoDosDias(
    private val reservas: Reservas,
    private val datasBloqueadas: DatasBloqueadas,
) {
    fun situacaoDe(data: LocalDate): SituacaoDoDia {
        if (reservas.temReservaNoDia(data)) return SituacaoDoDia.RESERVADO
        if (datasBloqueadas.contem(data)) return SituacaoDoDia.BLOQUEADO
        return SituacaoDoDia.LIVRE
    }
}
