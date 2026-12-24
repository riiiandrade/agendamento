package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.lembretes.LembreteDeReserva
import com.chacara.diarias.regras.reservas.IdDaReserva
import java.time.Clock
import java.time.LocalDateTime

/** Só agenda lembretes cujo horário ainda não passou. */
internal class AgendaDeLembretes(
    private val agendador: AgendadorDeLembretes,
    private val relogio: Clock,
) {
    suspend fun agendar(lembrete: LembreteDeReserva) {
        if (lembrete.jaPassou(LocalDateTime.now(relogio))) return
        agendador.agendar(lembrete.paraAgendamento())
    }

    suspend fun cancelar(id: IdDaReserva) = agendador.cancelar(id)
}
