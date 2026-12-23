package com.chacara.diarias.regras.reservas

class SemConflitoComReservas(private val reservas: Reservas) : ValidacaoDeReserva {
    override fun validar(reserva: Reserva): ResultadoDaValidacao {
        if (reservas.temConflitoCom(reserva.periodo, ignorando = reserva.id)) {
            return ResultadoDaValidacao.ConflitoComReserva
        }
        return ResultadoDaValidacao.Valida
    }
}
