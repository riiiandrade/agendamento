package com.chacara.diarias.regras.bloqueio

import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.reservas.ValidacaoDeReserva

class SemDiaBloqueado(private val datasBloqueadas: DatasBloqueadas) : ValidacaoDeReserva {
    override fun validar(reserva: Reserva): ResultadoDaValidacao {
        if (datasBloqueadas.bloqueia(reserva.periodo)) return ResultadoDaValidacao.DiaBloqueado
        return ResultadoDaValidacao.Valida
    }
}
