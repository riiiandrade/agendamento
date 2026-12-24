package com.chacara.diarias.telas.componentes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ANGULO_TROCA_DE_FOLHA = 90f
private const val DURACAO_TROCA_DE_FOLHA_MS = 250
private const val ALTURA_PULINHO_DP = 4f
private const val DURACAO_PULINHO_MS = 250
private const val DURACAO_SUBIDA_PULINHO_MS = 100
private const val ATRASO_BARRAS_FINANCEIRO_MS = 120
private const val DURACAO_BARRA_FINANCEIRO_MS = 250
private const val ANGULO_GIRO_ENGRENAGEM = 360f
private const val DURACAO_GIRO_ENGRENAGEM_MS = 400

data class EspecificacaoDeTrocaDeFolha(
    val ativa: Boolean,
    val anguloFinalGraus: Float,
    val duracaoMs: Int,
)

data class EspecificacaoDePulinho(
    val ativa: Boolean,
    val alturaDp: Float,
    val duracaoMs: Int,
)

data class EspecificacaoDeBarrasFinanceiro(
    val ativa: Boolean,
    val atrasoEntreBarrasMs: Int,
    val duracaoPorBarraMs: Int,
)

data class EspecificacaoDeGiroEngrenagem(
    val ativa: Boolean,
    val anguloTotalGraus: Float,
    val duracaoMs: Int,
)

fun especificacaoDeTrocaDeFolha(reduzirAnimacoes: Boolean): EspecificacaoDeTrocaDeFolha {
    if (reduzirAnimacoes) {
        return EspecificacaoDeTrocaDeFolha(ativa = false, anguloFinalGraus = 0f, duracaoMs = 0)
    }
    return EspecificacaoDeTrocaDeFolha(
        ativa = true,
        anguloFinalGraus = ANGULO_TROCA_DE_FOLHA,
        duracaoMs = DURACAO_TROCA_DE_FOLHA_MS,
    )
}

fun proximoNumeroDaFolha(diaAtualDoAparelho: Int): Int = diaAtualDoAparelho

fun numeroDaFolhaDeAgendamentos(dia: Int): String = dia.toString()

fun especificacaoDePulinho(reduzirAnimacoes: Boolean): EspecificacaoDePulinho {
    if (reduzirAnimacoes) {
        return EspecificacaoDePulinho(ativa = false, alturaDp = 0f, duracaoMs = 0)
    }
    return EspecificacaoDePulinho(
        ativa = true,
        alturaDp = ALTURA_PULINHO_DP,
        duracaoMs = DURACAO_PULINHO_MS,
    )
}

fun especificacaoDeBarrasFinanceiro(reduzirAnimacoes: Boolean): EspecificacaoDeBarrasFinanceiro {
    if (reduzirAnimacoes) {
        return EspecificacaoDeBarrasFinanceiro(
            ativa = false,
            atrasoEntreBarrasMs = 0,
            duracaoPorBarraMs = 0,
        )
    }
    return EspecificacaoDeBarrasFinanceiro(
        ativa = true,
        atrasoEntreBarrasMs = ATRASO_BARRAS_FINANCEIRO_MS,
        duracaoPorBarraMs = DURACAO_BARRA_FINANCEIRO_MS,
    )
}

fun especificacaoDeGiroEngrenagem(reduzirAnimacoes: Boolean): EspecificacaoDeGiroEngrenagem {
    if (reduzirAnimacoes) {
        return EspecificacaoDeGiroEngrenagem(ativa = false, anguloTotalGraus = 0f, duracaoMs = 0)
    }
    return EspecificacaoDeGiroEngrenagem(
        ativa = true,
        anguloTotalGraus = ANGULO_GIRO_ENGRENAGEM,
        duracaoMs = DURACAO_GIRO_ENGRENAGEM_MS,
    )
}

@Composable
fun IconeAnimadoDaAba(
    aba: AbaPrincipal,
    gatilho: Int,
    cor: Color,
    reduzirAnimacoes: Boolean,
    obterDiaAtual: () -> Int = { LocalDate.now().dayOfMonth },
) {
    when (aba) {
        AbaPrincipal.CALENDARIO -> IconeDeAgendamentosAnimado(
            gatilho = gatilho,
            cor = cor,
            reduzirAnimacoes = reduzirAnimacoes,
            obterDiaAtual = obterDiaAtual,
        )
        AbaPrincipal.CLIENTES -> IconeDeClientesAnimado(
            gatilho = gatilho,
            cor = cor,
            reduzirAnimacoes = reduzirAnimacoes,
        )
        AbaPrincipal.FINANCEIRO -> IconeDeFinanceiroAnimado(
            gatilho = gatilho,
            cor = cor,
            reduzirAnimacoes = reduzirAnimacoes,
        )
        AbaPrincipal.CONFIGURACOES -> IconeDeConfiguracoesAnimado(
            gatilho = gatilho,
            cor = cor,
            reduzirAnimacoes = reduzirAnimacoes,
        )
    }
}

@Composable
private fun IconeDeAgendamentosAnimado(
    gatilho: Int,
    cor: Color,
    reduzirAnimacoes: Boolean,
    obterDiaAtual: () -> Int,
) {
    val especificacao = especificacaoDeTrocaDeFolha(reduzirAnimacoes)
    var diaExibido by remember { mutableIntStateOf(obterDiaAtual()) }
    var diaDaFolhaDeTras by remember { mutableIntStateOf(diaExibido) }
    var trocandoFolha by remember { mutableStateOf(false) }
    val angulo = remember { Animatable(0f) }

    LaunchedEffect(gatilho, especificacao.ativa) {
        val diaAtual = proximoNumeroDaFolha(obterDiaAtual())
        if (gatilho == 0) {
            diaExibido = diaAtual
            diaDaFolhaDeTras = diaAtual
            return@LaunchedEffect
        }
        if (!especificacao.ativa) {
            diaExibido = diaAtual
            diaDaFolhaDeTras = diaAtual
            return@LaunchedEffect
        }
        diaDaFolhaDeTras = diaAtual
        trocandoFolha = true
        angulo.snapTo(0f)
        angulo.animateTo(
            targetValue = especificacao.anguloFinalGraus,
            animationSpec = tween(especificacao.duracaoMs, easing = FastOutLinearInEasing),
        )
        diaExibido = diaAtual
        trocandoFolha = false
        angulo.snapTo(0f)
    }

    Box(
        modifier = Modifier
            .size(24.dp)
            .semantics { contentDescription = AbaPrincipal.CALENDARIO.rotulo },
        contentAlignment = Alignment.Center,
    ) {
        if (trocandoFolha) {
            FolhaDoCalendario(
                numero = diaDaFolhaDeTras,
                cor = cor,
                tagDoNumero = "numero_folha_agendamentos",
            )
            val progresso = (angulo.value / especificacao.anguloFinalGraus.coerceAtLeast(1f)).coerceIn(0f, 1f)
            FolhaDoCalendario(
                numero = diaExibido,
                cor = cor,
                modifier = Modifier.graphicsLayer {
                    rotationX = -angulo.value
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    alpha = 1f - progresso
                },
            )
            return@Box
        }
        FolhaDoCalendario(
            numero = diaExibido,
            cor = cor,
            tagDoNumero = "numero_folha_agendamentos",
        )
    }
}

@Composable
private fun FolhaDoCalendario(
    numero: Int,
    cor: Color,
    modifier: Modifier = Modifier,
    tagDoNumero: String? = null,
) {
    val modificadorNumero = tagDoNumero?.let { Modifier.testTag(it) } ?: Modifier
    Box(
        modifier = modifier.size(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AbaPrincipal.CALENDARIO.icone,
            contentDescription = null,
            tint = cor,
        )
        Text(
            text = numeroDaFolhaDeAgendamentos(numero),
            fontSize = 8.sp,
            lineHeight = 8.sp,
            fontWeight = FontWeight.Bold,
            color = cor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .padding(top = 6.dp)
                .then(modificadorNumero),
        )
    }
}

@Composable
private fun IconeDeClientesAnimado(
    gatilho: Int,
    cor: Color,
    reduzirAnimacoes: Boolean,
) {
    val especificacao = especificacaoDePulinho(reduzirAnimacoes)
    val deslocamentoDp = remember { Animatable(0f) }

    LaunchedEffect(gatilho, especificacao.ativa) {
        if (gatilho == 0 || !especificacao.ativa) return@LaunchedEffect
        deslocamentoDp.snapTo(0f)
        deslocamentoDp.animateTo(
            targetValue = -especificacao.alturaDp,
            animationSpec = tween(DURACAO_SUBIDA_PULINHO_MS, easing = FastOutSlowInEasing),
        )
        deslocamentoDp.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )
    }

    Icon(
        imageVector = AbaPrincipal.CLIENTES.icone,
        contentDescription = AbaPrincipal.CLIENTES.rotulo,
        tint = cor,
        modifier = Modifier.graphicsLayer {
            translationY = deslocamentoDp.value.dp.toPx()
        },
    )
}

@Composable
private fun IconeDeFinanceiroAnimado(
    gatilho: Int,
    cor: Color,
    reduzirAnimacoes: Boolean,
) {
    val especificacao = especificacaoDeBarrasFinanceiro(reduzirAnimacoes)
    val barra1 = remember { Animatable(1f) }
    val barra2 = remember { Animatable(1f) }
    val barra3 = remember { Animatable(1f) }

    LaunchedEffect(gatilho, especificacao.ativa) {
        if (gatilho == 0 || !especificacao.ativa) return@LaunchedEffect
        val barras = listOf(barra1, barra2, barra3)
        barras.forEach { it.snapTo(0f) }
        barras.forEachIndexed { indice, barra ->
            launch {
                delay(indice * especificacao.atrasoEntreBarrasMs.toLong())
                barra.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(especificacao.duracaoPorBarraMs, easing = FastOutSlowInEasing),
                )
            }
        }
    }

    Canvas(
        modifier = Modifier
            .size(24.dp)
            .semantics { contentDescription = AbaPrincipal.FINANCEIRO.rotulo },
    ) {
        val escala = size.width / 24f
        val baseY = 20f * escala
        val larguraBarra = 4f * escala
        val definicoes = listOf(
            Triple(3f, 7f, barra1.value),
            Triple(10f, 12f, barra2.value),
            Triple(17f, 16f, barra3.value),
        )
        definicoes.forEach { (x, alturaMaxima, progresso) ->
            val alturaAtual = alturaMaxima * progresso * escala
            drawRect(
                color = cor,
                topLeft = Offset(x * escala, baseY - alturaAtual),
                size = Size(larguraBarra, alturaAtual),
            )
        }
    }
}

@Composable
private fun IconeDeConfiguracoesAnimado(
    gatilho: Int,
    cor: Color,
    reduzirAnimacoes: Boolean,
) {
    val especificacao = especificacaoDeGiroEngrenagem(reduzirAnimacoes)
    val angulo = remember { Animatable(0f) }

    LaunchedEffect(gatilho, especificacao.ativa) {
        if (gatilho == 0 || !especificacao.ativa) return@LaunchedEffect
        angulo.snapTo(0f)
        angulo.animateTo(
            targetValue = especificacao.anguloTotalGraus,
            animationSpec = tween(especificacao.duracaoMs, easing = FastOutSlowInEasing),
        )
    }

    Icon(
        imageVector = AbaPrincipal.CONFIGURACOES.icone,
        contentDescription = AbaPrincipal.CONFIGURACOES.rotulo,
        tint = cor,
        modifier = Modifier.graphicsLayer {
            rotationZ = angulo.value
        },
    )
}
