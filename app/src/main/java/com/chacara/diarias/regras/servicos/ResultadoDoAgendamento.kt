package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao

sealed interface ResultadoDoAgendamento {
    data class Salva(val id: IdDaReserva) : ResultadoDoAgendamento // EXC-026

    /** Conflito com outra reserva ou dia bloqueado. */
    data class Recusada(val motivo: ResultadoDaValidacao) : ResultadoDoAgendamento // EXC-027

    data object ReservaInexistente : ResultadoDoAgendamento
}
