package com.chacara.diarias.telas.resumo

import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.relatorio.DadosDoRelatorioMensal
import com.chacara.diarias.regras.relatorio.ReservaDoRelatorio
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import java.time.YearMonth
import org.junit.Assert.assertTrue
import org.junit.Test

class GeradorDeRelatorioPdfTest {

    @Test
    fun montaLinhasComTituloReservasSemInformacaoETotais() {
        val dados = DadosDoRelatorioMensal(
            reservas = listOf(
                ReservaDoRelatorio(
                    cliente = DadosDoCliente(1L, "Carlos Andrade", "(11) 98765-4321", null),
                    entrada = LocalDateTime.of(2027, 1, 10, 14, 0),
                    saida = LocalDateTime.of(2027, 1, 12, 12, 0),
                    valorTotal = Valor.deReais("450"),
                    valorRecebido = Valor.deReais("200"),
                    saldoAReceber = Valor.deReais("250"),
                    status = StatusDePagamento.PENDENTE,
                ),
                ReservaDoRelatorio(
                    cliente = DadosDoCliente(2L, "Mariana Silva", "(11) 91234-5678", null),
                    entrada = LocalDateTime.of(2027, 1, 15, 14, 0),
                    saida = LocalDateTime.of(2027, 1, 16, 12, 0),
                    valorTotal = Valor.deReais("300"),
                    valorRecebido = null,
                    saldoAReceber = null,
                    status = StatusDePagamento.SEM_INFORMACAO,
                ),
            ),
            totalRecebido = Valor.deReais("200"),
            totalAReceber = Valor.deReais("250"),
            quantidadeDeDiasAlugados = 3,
        )

        val linhas = montarLinhasDoRelatorio(YearMonth.of(2027, 1), dados)
        val textoCompleto = linhas.joinToString("\n")

        assertTrue(textoCompleto.contains("Relatório de Janeiro 2027"))
        assertTrue(textoCompleto.contains("Carlos Andrade"))
        assertTrue(textoCompleto.contains("Mariana Silva"))
        assertTrue(textoCompleto.contains("sem informação"))
        assertTrue(textoCompleto.contains("Total recebido: R$ 200,00"))
        assertTrue(textoCompleto.contains("Total a receber: R$ 250,00"))
        assertTrue(textoCompleto.contains("Dias alugados: 3"))
    }
}
