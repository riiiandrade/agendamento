package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.SemDiaBloqueado
import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.reservas.SemConflitoComReservas
import com.chacara.diarias.regras.reservas.ValidacoesDeReserva

/** Confere a reserva contra o que está gravado: outras reservas e dias bloqueados. */
internal class AvaliacaoDeReserva(
    private val reservas: RepositorioDeReservas,
    private val datasBloqueadas: RepositorioDeDatasBloqueadas,
) {
    suspend fun avaliar(reserva: Reserva): ResultadoDaValidacao {
        val regras = ValidacoesDeReserva(
            listOf(
                SemConflitoComReservas(reservas.listarTodas()),
                SemDiaBloqueado(datasBloqueadas.listarTodas()),
            ),
        )
        return regras.validar(reserva)
    }
}
