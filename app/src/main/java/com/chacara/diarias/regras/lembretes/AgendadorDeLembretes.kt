package com.chacara.diarias.regras.lembretes

import com.chacara.diarias.regras.reservas.IdDaReserva

interface AgendadorDeLembretes {
    /** Substitui qualquer lembrete já agendado para a mesma reserva. */
    suspend fun agendar(lembrete: DadosDoLembrete)

    suspend fun cancelar(idDaReserva: IdDaReserva)
}
