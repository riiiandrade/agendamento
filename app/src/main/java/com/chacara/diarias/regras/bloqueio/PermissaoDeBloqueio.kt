package com.chacara.diarias.regras.bloqueio

import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import java.time.LocalDate

/** Não permite bloquear um dia que já tem reserva. */
class PermissaoDeBloqueio(private val reservas: Reservas) {
    fun verificar(datas: List<LocalDate>): ResultadoDaValidacao {
        if (datas.any { reservas.temReservaNoDia(it) }) return ResultadoDaValidacao.DiaComReserva
        return ResultadoDaValidacao.Valida
    }
}
