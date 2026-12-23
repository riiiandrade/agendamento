package com.chacara.diarias.regras.pagamento

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PagamentoDaReservaTest {
    private fun reserva(recebido: String?) = Reserva(
        IdDaReserva(1),
        IdDoCliente(1),
        Periodo(LocalDateTime.parse("2026-01-23T14:00"), LocalDateTime.parse("2026-01-24T12:00")),
        Pagamento(Valor.deReais("500"), recebido?.let { Valor.deReais(it) }),
    )

    @Test
    fun recebidoIgualAoTotalEstaPago() {
        val reserva = reserva("500")
        assertEquals(StatusDePagamento.PAGO, reserva.status())
        assertEquals(Valor.ZERO, reserva.saldo())
    }

    @Test
    fun recebidoMaiorQueOTotalEstaPago() {
        val reserva = reserva("600")
        assertEquals(StatusDePagamento.PAGO, reserva.status())
        assertEquals(Valor.ZERO, reserva.saldo())
    }

    @Test
    fun recebidoMenorQueOTotalEstaPendenteComSaldo() {
        val reserva = reserva("200")
        assertEquals(StatusDePagamento.PENDENTE, reserva.status())
        assertEquals(Valor.deReais("300"), reserva.saldo())
    }

    @Test
    fun semValorRecebidoNaoTemInformacaoNemSaldo() {
        val reserva = reserva(null)
        assertEquals(StatusDePagamento.SEM_INFORMACAO, reserva.status())
        assertNull(reserva.saldo())
    }

    @Test
    fun registrarPagamentoDefineQuandoNulo() {
        val atualizada = reserva(null).registrarPagamento(Valor.deReais("100"))
        assertEquals(Valor.deReais("400"), atualizada.saldo())
    }

    @Test
    fun registrarPagamentoSomaAoRecebido() {
        val atualizada = reserva("100").registrarPagamento(Valor.deReais("400"))
        assertEquals(StatusDePagamento.PAGO, atualizada.status())
    }

    @Test
    fun registrarPagamentoNaoAlteraAReservaOriginal() {
        val original = reserva("100")
        original.registrarPagamento(Valor.deReais("400"))
        assertEquals(StatusDePagamento.PENDENTE, original.status())
    }

    @Test
    fun exibicaoTrazValoresStatusESaldo() {
        val dados = reserva("200").paraExibicao()
        assertEquals(Valor.deReais("500"), dados.valorTotal)
        assertEquals(Valor.deReais("200"), dados.valorRecebido)
        assertEquals(StatusDePagamento.PENDENTE, dados.status)
        assertEquals(Valor.deReais("300"), dados.saldo)
        assertEquals(1L, dados.id)
        assertEquals(1L, dados.idDoCliente)
    }
}
