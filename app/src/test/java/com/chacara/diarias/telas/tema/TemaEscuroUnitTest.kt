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
        assertEquals(Color(0xFFD92D20), PaletaClara.bloqueadoTexto)
        assertEquals(Color(0xFFFEE4E2), PaletaClara.bloqueadoFundo)
        assertEquals(Color(0xFFF8C300), PaletaClara.hojeBorda)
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
        assertEquals(Color(0xFFF04438), PaletaEscura.bloqueadoTexto)
        assertTrue(PaletaEscura.bloqueadoFundo.red > PaletaEscura.bloqueadoFundo.green)
        assertTrue(PaletaEscura.bloqueadoFundo.red > PaletaEscura.bloqueadoFundo.blue)
        assertEquals(Color(0xFFF8C300), PaletaEscura.hojeBorda)
        assertEquals(Color(0xFFF8C300), PaletaEscura.pendenteTexto)
        assertTrue(PaletaEscura.pagoTexto.green > PaletaEscura.pagoTexto.red)
    }

    @Test
    fun vermelhoDeBloqueioTemContrasteMinimoDeTresParaUmNosDoisTemas() {
        val contrasteClaro = razaoDeContraste(PaletaClara.bloqueadoTexto, PaletaClara.bloqueadoFundo)
        val contrasteEscuro = razaoDeContraste(PaletaEscura.bloqueadoTexto, PaletaEscura.bloqueadoFundo)
        assertTrue("Contraste claro insuficiente: $contrasteClaro", contrasteClaro >= 3.0)
        assertTrue("Contraste escuro insuficiente: $contrasteEscuro", contrasteEscuro >= 3.0)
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

    private fun razaoDeContraste(primeira: Color, segunda: Color): Double {
        val lumPrimeira = luminanciaRelativa(primeira)
        val lumSegunda = luminanciaRelativa(segunda)
        val maior = maxOf(lumPrimeira, lumSegunda)
        val menor = minOf(lumPrimeira, lumSegunda)
        return (maior + 0.05) / (menor + 0.05)
    }

    private fun luminanciaRelativa(cor: Color): Double {
        fun linearizar(canal: Float): Double {
            val valor = canal.toDouble()
            if (valor <= 0.03928) return valor / 12.92
            return Math.pow((valor + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * linearizar(cor.red) +
            0.7152 * linearizar(cor.green) +
            0.0722 * linearizar(cor.blue)
    }
}
