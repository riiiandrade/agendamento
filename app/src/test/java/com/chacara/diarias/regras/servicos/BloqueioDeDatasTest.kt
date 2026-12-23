package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BloqueioDeDatasTest {
    private val reservas = RepositorioDeReservasEmMemoria()
    private val datas = RepositorioDeDatasBloqueadasEmMemoria()
    private val bloqueio = BloqueioDeDatas(reservas, datas)

    private val dia23 = LocalDate.of(2026, 1, 23)
    private val dia24 = LocalDate.of(2026, 1, 24)

    @Test
    fun bloqueiaVariosDiasComMotivo() = runTest {
        val resultado = bloqueio.bloquear(listOf(dia23, dia24), "Manutenção")
        assertEquals(ResultadoDaValidacao.Valida, resultado)
        val bloqueadas = datas.listarTodas()
        assertTrue(bloqueadas.contem(dia23))
        assertTrue(bloqueadas.contem(dia24))
        assertEquals("Manutenção", bloqueadas.paraExibicao().first().motivo)
    }

    @Test
    fun motivoEmBrancoViraAusente() = runTest {
        bloqueio.bloquear(listOf(dia23), "  ")
        assertEquals(null, datas.listarTodas().paraExibicao().single().motivo)
    }

    @Test
    fun naoBloqueiaDiaComReservaENaoBloqueiaNenhum() = runTest {
        reservas.salvar(
            Reserva.nova(
                IdDoCliente(1),
                Periodo(LocalDateTime.parse("2026-01-24T14:00"), LocalDateTime.parse("2026-01-25T12:00")),
                Valor.deReais("100"),
                null,
            ),
        )
        val resultado = bloqueio.bloquear(listOf(dia23, dia24), null)
        assertEquals(ResultadoDaValidacao.DiaComReserva, resultado)
        assertFalse(datas.listarTodas().contem(dia23))
    }

    @Test
    fun desbloqueiaUmDia() = runTest {
        bloqueio.bloquear(listOf(dia23), null)
        bloqueio.desbloquear(dia23)
        assertFalse(bloqueio.observar().first().contem(dia23))
    }
}
