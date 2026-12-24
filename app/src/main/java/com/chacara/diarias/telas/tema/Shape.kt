package com.chacara.diarias.telas.tema

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val RaioUnico = RoundedCornerShape(12.dp)

data class FormasDoTema(
    val padrao: Shape,
    val pequena: Shape,
    val media: Shape,
    val grande: Shape,
    val cartao: Shape,
    val pilula: Shape,
)

val FormasPadrao = FormasDoTema(
    padrao = RaioUnico,
    pequena = RaioUnico,
    media = RaioUnico,
    grande = RaioUnico,
    cartao = RaioUnico,
    pilula = RaioUnico,
)

val FormasMaterial = Shapes(
    extraSmall = RaioUnico,
    small = RaioUnico,
    medium = RaioUnico,
    large = RaioUnico,
    extraLarge = RaioUnico,
)
