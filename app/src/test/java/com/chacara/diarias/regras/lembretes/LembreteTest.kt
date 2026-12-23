package com.chacara.diarias.regras.lembretes

import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.reservas.IdDaReserva
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LembreteTest {
    private fun hora(texto: String) = LocalDateTime.parse(texto)

    private fun lembrete(entrada: String, antecedencia: AntecedenciaDoLembrete) =
        LembreteDeReserva(IdDaReserva(7), Nome("Mariana Silva"), hora(entrada), antecedencia)

    @Test
    fun noDiaDaEntradaDisparaAsOitoHoras() {
        val horario = NoDiaDaEntrada.horarioPara(hora("2026-01-23T14:00"))
        assertEquals(hora("2026-01-23T08:00"), horario)
    }

    @Test
    fun entradaAntesDasOitoDisparaNoProprioHorario() {
        val horario = NoDiaDaEntrada.horarioPara(hora("2026-01-23T07:00"))
        assertEquals(hora("2026-01-23T07:00"), horario)
    }

    @Test
    fun entradaExatamenteAsOitoDisparaAsOito() {
        val horario = NoDiaDaEntrada.horarioPara(hora("2026-01-23T08:00"))
        assertEquals(hora("2026-01-23T08:00"), horario)
    }

    @Test
    fun horasAntesSubtraiDaEntrada() {
        val horario = HorasAntes(3).horarioPara(hora("2026-01-23T14:00"))
        assertEquals(hora("2026-01-23T11:00"), horario)
    }

    @Test
    fun horasAntesAceitaDeUmAQuarentaEOito() {
        HorasAntes(1)
        HorasAntes(48)
    }

    @Test(expected = IllegalArgumentException::class)
    fun horasAntesRejeitaZero() {
        HorasAntes(0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun horasAntesRejeitaMaisDeQuarentaEOito() {
        HorasAntes(49)
    }

    @Test
    fun converteHorasEmAntecedencia() {
        assertEquals(NoDiaDaEntrada, AntecedenciaDoLembrete.deHoras(0))
        assertEquals(HorasAntes(5), AntecedenciaDoLembrete.deHoras(5))
        assertEquals(0, NoDiaDaEntrada.emHoras())
        assertEquals(5, HorasAntes(5).emHoras())
    }

    @Test
    fun lembreteNoFuturoNaoPassou() {
        val lembrete = lembrete("2026-01-23T14:00", NoDiaDaEntrada)
        assertFalse(lembrete.jaPassou(hora("2026-01-23T07:59")))
    }

    @Test
    fun lembreteNoHorarioOuDepoisJaPassou() {
        val lembrete = lembrete("2026-01-23T14:00", NoDiaDaEntrada)
        assertTrue(lembrete.jaPassou(hora("2026-01-23T08:00")))
        assertTrue(lembrete.jaPassou(hora("2026-01-23T09:00")))
    }

    @Test
    fun textoNoDiaDaEntrada() {
        val lembrete = lembrete("2026-01-23T14:00", NoDiaDaEntrada)
        assertEquals("Mariana Silva entra hoje às 14:00", lembrete.texto())
    }

    @Test
    fun textoComUmDiaDeAntecedencia() {
        val lembrete = lembrete("2026-01-23T14:00", HorasAntes(24))
        assertEquals("Mariana Silva entra amanhã às 14:00", lembrete.texto())
    }

    @Test
    fun textoComDoisDiasDeAntecedencia() {
        val lembrete = lembrete("2026-01-23T14:00", HorasAntes(48))
        assertEquals("Mariana Silva entra em 23/01 às 14:00", lembrete.texto())
    }

    @Test
    fun agendamentoTrazIdHorarioETexto() {
        val dados = lembrete("2026-01-23T14:00", NoDiaDaEntrada).paraAgendamento()
        assertEquals(7L, dados.idDaReserva)
        assertEquals(hora("2026-01-23T08:00"), dados.horario)
        assertEquals("Mariana Silva entra hoje às 14:00", dados.texto)
    }
}
