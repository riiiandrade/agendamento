package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ResumoFinanceiroTest {
    private val reservas = RepositorioDeReservasEmMemoria()
    private val resumo = ResumoFinanceiro(reservas)

    @Test
    fun resumoDoMesAcompanhaOsDados() = runTest {
        reservas.salvar(
            Reserva.nova(
                IdDoCliente(1),
                Periodo(LocalDateTime.parse("2026-01-10T14:00"), LocalDateTime.parse("2026-01-11T12:00")),
                Valor.deReais("500"),
                Valor.deReais("200"),
            ),
        )
        val janeiro = resumo.observar(YearMonth.of(2026, 1)).first()
        assertEquals(Valor.deReais("200"), janeiro.totalRecebido)
        assertEquals(Valor.deReais("300"), janeiro.saldoAReceber)
        assertEquals(2, janeiro.diasAlugados)
        val fevereiro = resumo.observar(YearMonth.of(2026, 2)).first()
        assertEquals(0, fevereiro.diasAlugados)
    }
}
