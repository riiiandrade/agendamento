package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.bloqueio.SemDiaBloqueado
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ValidacaoDeReservaTest {
    private fun reserva(id: Long, entrada: String, saida: String) = Reserva(
        IdDaReserva(id),
        IdDoCliente(1),
        Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida)),
        Pagamento(Valor.deReais("100"), null),
    )

    private val existente = reserva(1, "2026-01-23T14:00", "2026-01-25T12:00")

    @Test
    fun semConflitoRetornaValida() {
        val regra: ValidacaoDeReserva = SemConflitoComReservas(Reservas(listOf(existente)))
        val nova = reserva(0, "2026-02-01T14:00", "2026-02-02T12:00")
        assertEquals(ResultadoDaValidacao.Valida, regra.validar(nova))
    }

    @Test
    fun conflitoRetornaConflitoComReserva() {
        val regra = SemConflitoComReservas(Reservas(listOf(existente)))
        val nova = reserva(0, "2026-01-24T14:00", "2026-01-26T12:00")
        assertEquals(ResultadoDaValidacao.ConflitoComReserva, regra.validar(nova))
    }

    @Test
    fun editarAReservaExistenteNaoConflitaComElaMesma() {
        val regra = SemConflitoComReservas(Reservas(listOf(existente)))
        val editada = reserva(1, "2026-01-23T14:00", "2026-01-26T12:00")
        assertEquals(ResultadoDaValidacao.Valida, regra.validar(editada))
    }

    @Test
    fun diaBloqueadoRetornaDiaBloqueado() {
        val bloqueadas = DatasBloqueadas(listOf(DataBloqueada(LocalDate.of(2026, 1, 24), null)))
        val regra = SemDiaBloqueado(bloqueadas)
        assertEquals(ResultadoDaValidacao.DiaBloqueado, regra.validar(existente))
    }

    @Test
    fun combinacaoDeRegrasRetornaPrimeiraFalha() {
        val bloqueadas = DatasBloqueadas(listOf(DataBloqueada(LocalDate.of(2026, 2, 1), null)))
        val regras = ValidacoesDeReserva(
            listOf(SemConflitoComReservas(Reservas(listOf(existente))), SemDiaBloqueado(bloqueadas)),
        )
        val nova = reserva(0, "2026-02-01T14:00", "2026-02-02T12:00")
        assertEquals(ResultadoDaValidacao.DiaBloqueado, regras.validar(nova))
        assertEquals(ResultadoDaValidacao.Valida, regras.validar(reserva(0, "2026-03-01T14:00", "2026-03-02T12:00")))
    }
}
