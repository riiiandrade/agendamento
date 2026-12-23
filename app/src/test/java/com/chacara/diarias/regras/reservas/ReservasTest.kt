package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReservasTest {
    private fun periodo(entrada: String, saida: String) =
        Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida))

    private fun reserva(id: Long, entrada: String, saida: String) = Reserva(
        IdDaReserva(id),
        IdDoCliente(1),
        periodo(entrada, saida),
        Pagamento(Valor.deReais("100"), null),
    )

    private val existente = reserva(1, "2026-01-23T14:00", "2026-01-25T12:00")
    private val reservas = Reservas(listOf(existente))

    @Test
    fun periodoSobrepostoConflita() {
        val novo = periodo("2026-01-24T10:00", "2026-01-26T12:00")
        assertTrue(reservas.temConflitoCom(novo))
    }

    @Test
    fun periodoEncostadoDepoisNaoConflita() {
        val novo = periodo("2026-01-25T12:00", "2026-01-26T12:00")
        assertFalse(reservas.temConflitoCom(novo))
    }

    @Test
    fun periodoEncostadoAntesNaoConflita() {
        val novo = periodo("2026-01-22T12:00", "2026-01-23T14:00")
        assertFalse(reservas.temConflitoCom(novo))
    }

    @Test
    fun periodoSeparadoNaoConflita() {
        val novo = periodo("2026-02-01T12:00", "2026-02-02T12:00")
        assertFalse(reservas.temConflitoCom(novo))
    }

    @Test
    fun periodoContidoConflita() {
        val novo = periodo("2026-01-24T08:00", "2026-01-24T20:00")
        assertTrue(reservas.temConflitoCom(novo))
    }

    @Test
    fun edicaoIgnoraAPropriaReserva() {
        val novo = periodo("2026-01-23T14:00", "2026-01-26T12:00")
        assertFalse(reservas.temConflitoCom(novo, ignorando = IdDaReserva(1)))
        assertTrue(reservas.temConflitoCom(novo, ignorando = IdDaReserva(2)))
    }

    @Test
    fun filtraPorMesDaEntrada() {
        val fevereiro = reserva(2, "2026-02-01T14:00", "2026-02-02T12:00")
        val todas = Reservas(listOf(existente, fevereiro))
        assertEquals(1, todas.doMes(YearMonth.of(2026, 2)).quantidade())
    }

    @Test
    fun filtraPorDiaOcupado() {
        assertEquals(1, reservas.doDia(LocalDate.of(2026, 1, 25)).quantidade())
        assertEquals(0, reservas.doDia(LocalDate.of(2026, 1, 26)).quantidade())
    }

    @Test
    fun encontraPorIdentificador() {
        assertEquals(existente, reservas.buscar(IdDaReserva(1)))
    }
}
