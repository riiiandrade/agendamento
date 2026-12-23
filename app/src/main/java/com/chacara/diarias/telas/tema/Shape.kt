package com.chacara.diarias.telas.tema

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

data class FormasDoTema(
    val pequena: Shape,
    val media: Shape,
    val grande: Shape,
    val cartao: Shape,
    val pilula: Shape,
)

val FormasPadrao = FormasDoTema(
    pequena = RoundedCornerShape(8.dp),
    media = RoundedCornerShape(10.dp),
    grande = RoundedCornerShape(12.dp),
    cartao = RoundedCornerShape(14.dp),
    pilula = RoundedCornerShape(28.dp),
)

val FormasMaterial = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
