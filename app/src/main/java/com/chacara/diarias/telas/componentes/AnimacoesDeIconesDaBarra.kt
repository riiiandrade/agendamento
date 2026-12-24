package com.chacara.diarias.telas.componentes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer

private const val ANGULO_VIRAR_PAGINA = 15f
private const val DURACAO_VIRAR_PAGINA_MS = 300
private const val DURACAO_IDA_VIRAR_PAGINA_MS = 90
private const val DURACAO_VOLTA_VIRAR_PAGINA_MS = 210

data class EspecificacaoDeVirarPagina(
    val ativa: Boolean,
    val anguloMaximoGraus: Float,
    val duracaoMs: Int,
)

fun especificacaoDeVirarPagina(reduzirAnimacoes: Boolean): EspecificacaoDeVirarPagina {
    if (reduzirAnimacoes) {
        return EspecificacaoDeVirarPagina(ativa = false, anguloMaximoGraus = 0f, duracaoMs = 0)
    }
    return EspecificacaoDeVirarPagina(
        ativa = true,
        anguloMaximoGraus = ANGULO_VIRAR_PAGINA,
        duracaoMs = DURACAO_VIRAR_PAGINA_MS,
    )
}

@Composable
fun IconeAnimadoDaAba(
    aba: AbaPrincipal,
    gatilho: Int,
    cor: Color,
    reduzirAnimacoes: Boolean,
) {
    when (aba) {
        AbaPrincipal.CALENDARIO -> IconeDeAgendamentosAnimado(
            gatilho = gatilho,
            cor = cor,
            reduzirAnimacoes = reduzirAnimacoes,
        )
        else -> Icon(
            imageVector = aba.icone,
            contentDescription = aba.rotulo,
            tint = cor,
        )
    }
}

@Composable
private fun IconeDeAgendamentosAnimado(
    gatilho: Int,
    cor: Color,
    reduzirAnimacoes: Boolean,
) {
    val especificacao = especificacaoDeVirarPagina(reduzirAnimacoes)
    val angulo = remember { Animatable(0f) }

    LaunchedEffect(gatilho, especificacao.ativa) {
        if (gatilho == 0 || !especificacao.ativa) return@LaunchedEffect
        angulo.snapTo(0f)
        angulo.animateTo(
            targetValue = especificacao.anguloMaximoGraus,
            animationSpec = tween(DURACAO_IDA_VIRAR_PAGINA_MS, easing = FastOutSlowInEasing),
        )
        angulo.animateTo(
            targetValue = 0f,
            animationSpec = tween(DURACAO_VOLTA_VIRAR_PAGINA_MS, easing = FastOutSlowInEasing),
        )
    }

    Icon(
        imageVector = AbaPrincipal.CALENDARIO.icone,
        contentDescription = AbaPrincipal.CALENDARIO.rotulo,
        tint = cor,
        modifier = Modifier.graphicsLayer {
            rotationX = angulo.value
            transformOrigin = TransformOrigin(0.5f, 0f)
        },
    )
}
