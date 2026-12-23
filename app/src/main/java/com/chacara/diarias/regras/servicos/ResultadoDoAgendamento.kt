package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao

sealed interface ResultadoDoAgendamento {
    data class Salva(val id: IdDaReserva) : ResultadoDoAgendamento

    /** Conflito com outra reserva ou dia bloqueado. */
    data class Recusada(val motivo: ResultadoDaValidacao) : ResultadoDoAgendamento

    data object ReservaInexistente : ResultadoDoAgendamento
}
