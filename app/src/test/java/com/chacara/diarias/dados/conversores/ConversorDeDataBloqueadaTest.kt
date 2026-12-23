package com.chacara.diarias.dados.conversores

import com.chacara.diarias.dados.entidades.DataBloqueadaEntidade
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversorDeDataBloqueadaTest {
    private val conversor = ConversorDeDataBloqueada(ConversorDeMomento(ZoneId.of("America/Sao_Paulo")))
    private val data = LocalDate.of(2026, 3, 1)

    @Test
    fun converteParaEntidadeComEpochDia() {
        val entidade = conversor.paraEntidade(DataBloqueada(data, "Manutenção"))

        assertEquals(DataBloqueadaEntidade(0, data.toEpochDay(), "Manutenção"), entidade)
    }

    @Test
    fun converteDeVoltaComMotivoNulo() {
        val volta = conversor.paraDominio(DataBloqueadaEntidade(4, data.toEpochDay(), null))

        assertEquals(DataBloqueada(data, null), volta)
    }
}
