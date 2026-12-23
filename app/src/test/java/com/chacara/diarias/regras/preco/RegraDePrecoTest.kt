package com.chacara.diarias.regras.preco

import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class RegraDePrecoTest {
    private val tabela = TabelaDePrecos(Valor.deReais("100"), Valor.deReais("200"))
    private val regra: RegraDePreco = PrecoPorDiaria(tabela)

    private fun periodo(entrada: String, saida: String) =
        Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida))

    @Test
    fun somenteDiasDeSemana() {
        val valor = regra.valorDe(periodo("2026-01-19T14:00", "2026-01-22T12:00"))
        assertEquals(Valor.deReais("300"), valor)
    }

    @Test
    fun sabadoCobraFimDeSemana() {
        val valor = regra.valorDe(periodo("2026-01-24T14:00", "2026-01-25T12:00"))
        assertEquals(Valor.deReais("200"), valor)
    }

    @Test
    fun domingoCobraFimDeSemana() {
        val valor = regra.valorDe(periodo("2026-01-25T14:00", "2026-01-26T12:00"))
        assertEquals(Valor.deReais("200"), valor)
    }

    @Test
    fun periodoMistoSomaDiaADia() {
        val valor = regra.valorDe(periodo("2026-01-23T14:00", "2026-01-26T12:00"))
        assertEquals(Valor.deReais("500"), valor)
    }

    @Test
    fun mesmoDiaCobraUmaDiaria() {
        assertEquals(
            Valor.deReais("100"),
            regra.valorDe(periodo("2026-01-20T09:00", "2026-01-20T18:00")),
        )
        assertEquals(
            Valor.deReais("200"),
            regra.valorDe(periodo("2026-01-24T09:00", "2026-01-24T18:00")),
        )
    }

    @Test
    fun pernoiteDeSextaParaSabadoCobraSoSexta() {
        val valor = regra.valorDe(periodo("2026-01-23T14:00", "2026-01-24T12:00"))
        assertEquals(Valor.deReais("100"), valor)
    }

    @Test
    fun valorManualPrevalece() {
        val manual: RegraDePreco = PrecoManual(Valor.deReais("350"))
        val valor = manual.valorDe(periodo("2026-01-23T14:00", "2026-01-26T12:00"))
        assertEquals(Valor.deReais("350"), valor)
    }
}
