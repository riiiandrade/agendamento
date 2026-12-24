package com.chacara.diarias.telas.calendario

import androidx.compose.ui.graphics.Color
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TelaDoCalendarioUnitTest {

    @Test
    fun diaBloqueadoUsaVermelhoECadeadoNosDoisTemas() {
        val estiloClaro = estiloVisualDoDia(
            situacao = SituacaoDoDia.BLOQUEADO,
            selecionado = false,
            ehHoje = false,
            cores = PaletaClara,
        )
        assertEquals(Color(0xFFFEE4E2), estiloClaro.corFundo)
        assertEquals(Color(0xFFD92D20), estiloClaro.corTexto)
        assertTrue(estiloClaro.exibirCadeado)
        assertEquals(Color(0xFFD92D20), estiloClaro.corDoCadeado)
        assertNull(estiloClaro.corDaBorda)

        val estiloEscuro = estiloVisualDoDia(
            situacao = SituacaoDoDia.BLOQUEADO,
            selecionado = false,
            ehHoje = false,
            cores = PaletaEscura,
        )
        assertEquals(PaletaEscura.bloqueadoFundo, estiloEscuro.corFundo)
        assertEquals(Color(0xFFF04438), estiloEscuro.corTexto)
        assertTrue(estiloEscuro.exibirCadeado)
        assertEquals(Color(0xFFF04438), estiloEscuro.corDoCadeado)
        assertNull(estiloEscuro.corDaBorda)
    }

    @Test
    fun legendaBloqueadoUsaMesmoVermelhoECadeadoNosDoisTemas() {
        val legendaClara = estiloDaLegendaBloqueado(PaletaClara)
        assertEquals(PaletaClara.bloqueadoFundo, legendaClara.corFundo)
        assertEquals(PaletaClara.bloqueadoTexto, legendaClara.corDoIcone)
        assertTrue(legendaClara.exibirCadeado)

        val legendaEscura = estiloDaLegendaBloqueado(PaletaEscura)
        assertEquals(PaletaEscura.bloqueadoFundo, legendaEscura.corFundo)
        assertEquals(PaletaEscura.bloqueadoTexto, legendaEscura.corDoIcone)
        assertTrue(legendaEscura.exibirCadeado)
    }

    @Test
    fun diaDeHojeMantemContornoDouradoSemPreencherCelulaNosDoisTemas() {
        val hojeClaro = estiloVisualDoDia(
            situacao = SituacaoDoDia.LIVRE,
            selecionado = false,
            ehHoje = true,
            cores = PaletaClara,
        )
        assertEquals(Color(0xFFF8C300), hojeClaro.corDaBorda)
        assertEquals(PaletaClara.livreFundo, hojeClaro.corFundo)
        assertNotEquals(Color(0xFFF8C300), hojeClaro.corFundo)

        val hojeEscuro = estiloVisualDoDia(
            situacao = SituacaoDoDia.LIVRE,
            selecionado = false,
            ehHoje = true,
            cores = PaletaEscura,
        )
        assertEquals(Color(0xFFF8C300), hojeEscuro.corDaBorda)
        assertEquals(PaletaEscura.livreFundo, hojeEscuro.corFundo)
        assertNotEquals(Color(0xFFF8C300), hojeEscuro.corFundo)
    }

    @Test
    fun tituloEEstiloDaListaDeReservasSeguemRegrasSemCaixa() {
        assertEquals("Reservas do mês", tituloDaListaDeReservas(null))
        assertEquals("Reservas do dia 24/12", tituloDaListaDeReservas(LocalDate.of(2026, 12, 24)))

        val estilo = estiloDaListaDeReservasDoCalendario()
        assertFalse(estilo.temCaixa)
        assertFalse(estilo.temFundo)
    }
}
