package com.chacara.diarias.regras.bloqueio

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class PermissaoDeBloqueioTest {
    private val reserva = Reserva(
        IdDaReserva(1),
        IdDoCliente(1),
        Periodo(LocalDateTime.parse("2026-01-23T14:00"), LocalDateTime.parse("2026-01-24T12:00")),
        Pagamento(Valor.deReais("100"), null),
    )
    private val permissao = PermissaoDeBloqueio(Reservas(listOf(reserva)))

    @Test
    fun diaLivreEhPermitido() {
        val resultado = permissao.verificar(listOf(LocalDate.of(2026, 1, 25)))
        assertEquals(ResultadoDaValidacao.Valida, resultado)
    }

    @Test
    fun diaComReservaNaoEhPermitido() {
        val resultado = permissao.verificar(listOf(LocalDate.of(2026, 1, 25), LocalDate.of(2026, 1, 24)))
        assertEquals(ResultadoDaValidacao.DiaComReserva, resultado)
    }
}
