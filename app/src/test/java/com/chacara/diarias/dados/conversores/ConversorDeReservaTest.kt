package com.chacara.diarias.dados.conversores

import com.chacara.diarias.dados.entidades.ReservaEntidade
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversorDeReservaTest {
    private val zona = ZoneId.of("America/Sao_Paulo")
    private val conversor = ConversorDeReserva(ConversorDeMomento(zona))
    private val periodo = Periodo(LocalDateTime.of(2026, 1, 23, 14, 0), LocalDateTime.of(2026, 1, 25, 12, 0))

    @Test
    fun converteReservaParaEntidade() {
        val reserva = Reserva.nova(IdDoCliente(2), periodo, Valor.deReais("900.00"), Valor.deReais("300.50"))
            .comId(IdDaReserva(5))

        val entidade = conversor.paraEntidade(reserva)

        assertEquals(
            ReservaEntidade(5, 2, 1769187600000L, 1769353200000L, 90000, 30050),
            entidade,
        )
    }

    @Test
    fun recebidoNuloPermaneceNulo() {
        val reserva = Reserva.nova(IdDoCliente(2), periodo, Valor.deReais("900.00"), null)

        assertEquals(null, conversor.paraEntidade(reserva).valorRecebidoEmCentavos)
    }

    @Test
    fun entidadeVoltaAoMesmoDominio() {
        val reserva = Reserva.nova(IdDoCliente(2), periodo, Valor.deReais("900.00"), Valor.ZERO)
            .comId(IdDaReserva(9))

        val volta = conversor.paraDominio(conversor.paraEntidade(reserva))

        assertEquals(reserva, volta)
    }
}
