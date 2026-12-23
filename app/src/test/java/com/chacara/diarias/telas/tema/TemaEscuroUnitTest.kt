package com.chacara.diarias.telas.tema

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemaEscuroUnitTest {

    @Test
    fun paletaEscuraDefineFundoAzulMarinhoBotaoRoxoEStatusCorretos() {
        assertTrue(PaletaEscura.fundoTela.luminance() < 0.12f)
        assertTrue(PaletaEscura.fundoTela.blue > PaletaEscura.fundoTela.red)
        assertTrue(PaletaEscura.primaria.blue > PaletaEscura.primaria.green)
        assertTrue(PaletaEscura.primaria.red > 0.3f)
        assertTrue(PaletaEscura.textoPrincipal.luminance() > 0.8f)
        assertTrue(PaletaEscura.textoSecundario.luminance() > 0.35f)
        assertTrue(PaletaEscura.reservadoTexto.green > PaletaEscura.reservadoTexto.red)
        assertTrue(PaletaEscura.bloqueadoTexto.red > PaletaEscura.bloqueadoTexto.green)
        assertTrue(PaletaEscura.livreFundo.luminance() < 0.25f)
    }

    @Test
    fun esquemaMaterialEscuroUsaCoresDaPaletaCentralizada() {
        val esquema = esquemaDeCoresDe(PaletaEscura)
        assertEquals(PaletaEscura.fundoTela, esquema.background)
        assertEquals(PaletaEscura.superficieCartao, esquema.surface)
        assertEquals(PaletaEscura.primaria, esquema.primary)
        assertEquals(PaletaEscura.textoPrincipal, esquema.onBackground)
    }
}
