package com.chacara.diarias.regras.reservas

interface ValidacaoDeReserva {
    fun validar(reserva: Reserva): ResultadoDaValidacao
}
