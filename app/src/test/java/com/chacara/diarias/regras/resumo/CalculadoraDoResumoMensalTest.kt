package com.chacara.diarias.regras.resumo

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraDoResumoMensalTest {
    private fun reserva(id: Long, entrada: String, saida: String, total: String, recebido: String?) =
        Reserva(
            IdDaReserva(id),
            IdDoCliente(1),
            Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida)),
            Pagamento(Valor.deReais(total), recebido?.let { Valor.deReais(it) }),
        )

    private val janeiro = CalculadoraDoResumoMensal(YearMonth.of(2026, 1))
    private val fevereiro = CalculadoraDoResumoMensal(YearMonth.of(2026, 2))

    @Test
    fun mesSemReservasTemResumoZerado() {
        val resumo = janeiro.calcular(Reservas(emptyList()))
        assertEquals(Valor.ZERO, resumo.totalRecebido)
        assertEquals(Valor.ZERO, resumo.saldoAReceber)
        assertEquals(0, resumo.diasAlugados)
        assertEquals(0, resumo.reservasSemInformacao)
    }

    @Test
    fun somaRecebidoESaldoDasReservasDoMes() {
        val reservas = Reservas(
            listOf(
                reserva(1, "2026-01-10T14:00", "2026-01-12T12:00", "500", "500"),
                reserva(2, "2026-01-20T14:00", "2026-01-21T12:00", "300", "100"),
            ),
        )
        val resumo = janeiro.calcular(reservas)
        assertEquals(Valor.deReais("600"), resumo.totalRecebido)
        assertEquals(Valor.deReais("200"), resumo.saldoAReceber)
        assertEquals(5, resumo.diasAlugados)
    }

    @Test
    fun reservaSemInformacaoFicaForaDoSaldoEEhContada() {
        val reservas = Reservas(listOf(reserva(1, "2026-01-10T14:00", "2026-01-11T12:00", "500", null)))
        val resumo = janeiro.calcular(reservas)
        assertEquals(Valor.ZERO, resumo.totalRecebido)
        assertEquals(Valor.ZERO, resumo.saldoAReceber)
        assertEquals(1, resumo.reservasSemInformacao)
        assertEquals(2, resumo.diasAlugados)
    }

    @Test
    fun reservaQueAtravessaOMesPertenceAoMesDaEntradaNoFinanceiro() {
        val reservas = Reservas(listOf(reserva(1, "2026-01-30T14:00", "2026-02-02T12:00", "900", "300")))
        val resumoDeJaneiro = janeiro.calcular(reservas)
        val resumoDeFevereiro = fevereiro.calcular(reservas)
        assertEquals(Valor.deReais("300"), resumoDeJaneiro.totalRecebido)
        assertEquals(Valor.deReais("600"), resumoDeJaneiro.saldoAReceber)
        assertEquals(Valor.ZERO, resumoDeFevereiro.totalRecebido)
        assertEquals(Valor.ZERO, resumoDeFevereiro.saldoAReceber)
    }

    @Test
    fun reservaQueAtravessaOMesContaDiasEmCadaMes() {
        val reservas = Reservas(listOf(reserva(1, "2026-01-30T14:00", "2026-02-02T12:00", "900", "300")))
        assertEquals(2, janeiro.calcular(reservas).diasAlugados)
        assertEquals(2, fevereiro.calcular(reservas).diasAlugados)
    }

    @Test
    fun diasSobrepostosEntreReservasSaoContadosUmaVez() {
        val reservas = Reservas(
            listOf(
                reserva(1, "2026-01-10T08:00", "2026-01-10T12:00", "100", "100"),
                reserva(2, "2026-01-10T14:00", "2026-01-10T18:00", "100", "100"),
            ),
        )
        assertEquals(1, janeiro.calcular(reservas).diasAlugados)
    }
}
