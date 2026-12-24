package com.chacara.diarias.telas.tema

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val EstiloTitulo = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 28.sp,
)

private val EstiloCorpo = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

private val EstiloLegenda = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 18.sp,
)

/** Três níveis tipográficos claros: título, corpo e legenda. */
val Typography = Typography(
    headlineSmall = EstiloTitulo,
    titleLarge = EstiloTitulo,
    titleMedium = EstiloTitulo.copy(fontSize = 18.sp, lineHeight = 24.sp),
    bodyLarge = EstiloCorpo,
    bodyMedium = EstiloCorpo,
    labelLarge = EstiloCorpo.copy(fontWeight = FontWeight.Medium),
    bodySmall = EstiloLegenda.copy(fontWeight = FontWeight.Normal),
    labelMedium = EstiloLegenda,
    labelSmall = EstiloLegenda,
)
