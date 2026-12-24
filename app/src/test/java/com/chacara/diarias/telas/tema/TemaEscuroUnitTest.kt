package com.chacara.diarias.telas.tema

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemaEscuroUnitTest {

    @Test
    fun paletaClaraUsaTokensOficiaisDaIdentidadeGremio() {
        assertEquals(Color(0xFFF5F7F9), PaletaClara.fundoTela)
        assertEquals(Color(0xFFFFFFFF), PaletaClara.superficieCartao)
        assertEquals(Color(0xFFEEF2F5), PaletaClara.superficieSecundaria)
        assertEquals(Color(0xFF17212B), PaletaClara.textoPrincipal)
        assertEquals(Color(0xFF667482), PaletaClara.textoSecundario)
        assertEquals(Color(0xFFDCE3E8), PaletaClara.bordaSuave)
        assertEquals(Color(0xFF0D80BF), PaletaClara.primaria)
        assertEquals(Color(0xFFFFFFFF), PaletaClara.sobrePrimaria)
        assertEquals(Color(0xFFDDF2FC), PaletaClara.primariaSuave)
        assertEquals(Color(0xFFABAAAA), PaletaClara.prata)
        assertTrue(PaletaClara.pagoTexto.green > PaletaClara.pagoTexto.red)
    }

    @Test
    fun paletaEscuraUsaTokensOficiaisDaIdentidadeGremio() {
        assertEquals(Color(0xFF07131D), PaletaEscura.fundoTela)
        assertEquals(Color(0xFF101F2B), PaletaEscura.superficieCartao)
        assertEquals(Color(0xFF172A38), PaletaEscura.superficieSecundaria)
        assertEquals(Color(0xFFFFFFFF), PaletaEscura.textoPrincipal)
        assertEquals(Color(0xFFABAAAA), PaletaEscura.textoSecundario)
        assertEquals(Color(0xFF2A3D4B), PaletaEscura.bordaSuave)
        assertEquals(Color(0xFF0D80BF), PaletaEscura.primaria)
        assertEquals(Color(0xFF1599D8), PaletaEscura.primariaPressionada)
        assertEquals(Color(0xFF123D56), PaletaEscura.primariaSuave)
        assertEquals(Color(0xFFF8C300), PaletaEscura.bloqueadoTexto)
        assertTrue(PaletaEscura.pagoTexto.green > PaletaEscura.pagoTexto.red)
    }

    @Test
    fun esquemasMaterialClaroEEscuroUsamPaletasCentralizadas() {
        val esquemaClaro = esquemaDeCoresDe(PaletaClara, temaEscuro = false)
        assertEquals(PaletaClara.fundoTela, esquemaClaro.background)
        assertEquals(PaletaClara.superficieCartao, esquemaClaro.surface)
        assertEquals(PaletaClara.primaria, esquemaClaro.primary)
        assertEquals(PaletaClara.textoPrincipal, esquemaClaro.onBackground)

        val esquemaEscuro = esquemaDeCoresDe(PaletaEscura, temaEscuro = true)
        assertEquals(PaletaEscura.fundoTela, esquemaEscuro.background)
        assertEquals(PaletaEscura.superficieCartao, esquemaEscuro.surface)
        assertEquals(PaletaEscura.primaria, esquemaEscuro.primary)
        assertEquals(PaletaEscura.textoPrincipal, esquemaEscuro.onBackground)
    }

    @Test
    fun formasEEspacamentosSeguemEscalaUnicaEAlvoDeToqueMinimo() {
        assertEquals(FormasPadrao.padrao, FormasPadrao.cartao)
        assertEquals(FormasPadrao.padrao, FormasPadrao.media)
        assertEquals(FormasPadrao.padrao, FormasPadrao.grande)
        assertEquals(4f, Espacamento.extraPequeno.value)
        assertEquals(8f, Espacamento.pequeno.value)
        assertEquals(16f, Espacamento.medio.value)
        assertEquals(24f, Espacamento.grande.value)
        assertTrue(Espacamento.alturaMinimaToque.value >= 48f)
    }

    @Test
    fun tipografiaUsaPlusJakartaSansParaDestaqueETituloEInterParaOResto() {
        val tipografiaClara = tipografiaPara(PaletaClara)
        assertEquals(FontePlusJakartaSans, tipografiaClara.headlineSmall.fontFamily)
        assertEquals(FontWeight.Bold, tipografiaClara.headlineSmall.fontWeight)
        assertEquals(FontePlusJakartaSans, tipografiaClara.titleLarge.fontFamily)
        assertEquals(FontWeight.SemiBold, tipografiaClara.titleLarge.fontWeight)
        assertEquals(FonteInter, tipografiaClara.labelLarge.fontFamily)
        assertEquals(FontWeight.SemiBold, tipografiaClara.labelLarge.fontWeight)
        assertEquals(FonteInter, tipografiaClara.bodyMedium.fontFamily)
        assertEquals(FontWeight.Normal, tipografiaClara.bodyMedium.fontWeight)
        assertEquals(FonteInter, tipografiaClara.bodySmall.fontFamily)
        assertEquals(PaletaClara.textoSecundario, tipografiaClara.bodySmall.color)

        val tipografiaEscura = tipografiaPara(PaletaEscura)
        assertEquals(PaletaEscura.textoSecundario, tipografiaEscura.bodySmall.color)
    }
}
