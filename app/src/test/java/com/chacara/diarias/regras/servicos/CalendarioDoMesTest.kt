package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarioDoMesTest {
    private val reservas = RepositorioDeReservasEmMemoria()
    private val datas = RepositorioDeDatasBloqueadasEmMemoria()
    private val calendario = CalendarioDoMes(reservas, datas)

    @Test
    fun marcaLivreReservadoEBloqueado() = runTest {
        reservas.salvar(
            Reserva.nova(
                IdDoCliente(1),
                Periodo(LocalDateTime.parse("2026-01-30T14:00"), LocalDateTime.parse("2026-02-01T12:00")),
                Valor.deReais("100"),
                null,
            ),
        )
        datas.bloquear(DataBloqueada(LocalDate.of(2026, 1, 10), null))
        val dias = calendario.observar(YearMonth.of(2026, 1)).first()
        assertEquals(31, dias.paraExibicao().size)
        assertEquals(SituacaoDoDia.LIVRE, dias.situacaoDe(LocalDate.of(2026, 1, 5)))
        assertEquals(SituacaoDoDia.BLOQUEADO, dias.situacaoDe(LocalDate.of(2026, 1, 10)))
        assertEquals(SituacaoDoDia.RESERVADO, dias.situacaoDe(LocalDate.of(2026, 1, 31)))
    }

    @Test
    fun reservaQueVemDoMesAnteriorOcupaOInicioDoMes() = runTest {
        reservas.salvar(
            Reserva.nova(
                IdDoCliente(1),
                Periodo(LocalDateTime.parse("2026-01-31T14:00"), LocalDateTime.parse("2026-02-02T12:00")),
                Valor.deReais("100"),
                null,
            ),
        )
        val dias = calendario.observar(YearMonth.of(2026, 2)).first()
        assertEquals(SituacaoDoDia.RESERVADO, dias.situacaoDe(LocalDate.of(2026, 2, 1)))
        assertEquals(SituacaoDoDia.RESERVADO, dias.situacaoDe(LocalDate.of(2026, 2, 2)))
        assertEquals(SituacaoDoDia.LIVRE, dias.situacaoDe(LocalDate.of(2026, 2, 3)))
    }
}
