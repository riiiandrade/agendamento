package com.chacara.diarias.telas.tema

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chacara.diarias.R

val FontePlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

val FonteInter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

private val EstiloValorDeDestaque = TextStyle(
    fontFamily = FontePlusJakartaSans,
    fontWeight = FontWeight.Bold,
    fontSize = 28.sp,
    lineHeight = 34.sp,
)

private val EstiloTituloDeTela = TextStyle(
    fontFamily = FontePlusJakartaSans,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 26.sp,
)

private val EstiloSecaoEBotao = TextStyle(
    fontFamily = FonteInter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 22.sp,
)

private val EstiloTextoCorrido = TextStyle(
    fontFamily = FonteInter,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 22.sp,
)

/**
 * Escala única de tipografia do app:
 * - Valor de destaque: Plus Jakarta Sans Bold
 * - Título de tela: Plus Jakarta Sans SemiBold
 * - Título de seção e botão: Inter SemiBold
 * - Texto corrido: Inter Regular
 * - Rótulo e legenda: Inter Regular pequeno na cor secundária
 */
fun tipografiaPara(cores: CoresDoTema): Typography {
    val estiloRotuloELegenda = TextStyle(
        fontFamily = FonteInter,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = cores.textoSecundario,
    )
    return Typography(
        displayLarge = EstiloValorDeDestaque,
        displayMedium = EstiloValorDeDestaque,
        displaySmall = EstiloValorDeDestaque,
        headlineLarge = EstiloValorDeDestaque,
        headlineMedium = EstiloValorDeDestaque,
        headlineSmall = EstiloValorDeDestaque,
        titleLarge = EstiloTituloDeTela,
        titleMedium = EstiloTituloDeTela,
        titleSmall = EstiloSecaoEBotao,
        bodyLarge = EstiloTextoCorrido,
        bodyMedium = EstiloTextoCorrido,
        bodySmall = estiloRotuloELegenda,
        labelLarge = EstiloSecaoEBotao,
        labelMedium = estiloRotuloELegenda,
        labelSmall = estiloRotuloELegenda,
    )
}
