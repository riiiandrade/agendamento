package com.chacara.diarias.telas.dia

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.chacara.diarias.telas.navegacao.animacoesReduzidasNoSistema

private const val DURACAO_PAINEL_DO_DIA_MS = 250

data class ConfiguracaoDoPainelDoDia(
    val animado: Boolean,
    val duracaoEmMilissegundos: Int,
)

fun configuracaoDoPainelDoDia(reduzirAnimacoes: Boolean): ConfiguracaoDoPainelDoDia {
    if (reduzirAnimacoes) {
        return ConfiguracaoDoPainelDoDia(animado = false, duracaoEmMilissegundos = 0)
    }
    return ConfiguracaoDoPainelDoDia(animado = true, duracaoEmMilissegundos = DURACAO_PAINEL_DO_DIA_MS)
}

@Composable
fun PainelAnimadoDoDia(
    visivel: Boolean,
    reduzirAnimacoes: Boolean = animacoesReduzidasNoSistema(LocalContext.current),
    modifier: Modifier = Modifier,
    conteudo: @Composable () -> Unit,
) {
    val configuracao = configuracaoDoPainelDoDia(reduzirAnimacoes)
    val entrada = entradaDoPainel(configuracao)
    val saida = saidaDoPainel(configuracao)

    AnimatedVisibility(
        visible = visivel,
        modifier = modifier,
        enter = entrada,
        exit = saida,
        label = "painelReservasDoDia",
    ) {
        conteudo()
    }
}

private fun entradaDoPainel(configuracao: ConfiguracaoDoPainelDoDia): EnterTransition {
    if (!configuracao.animado) return EnterTransition.None
    return slideInVertically(tween(configuracao.duracaoEmMilissegundos)) { it }
}

private fun saidaDoPainel(configuracao: ConfiguracaoDoPainelDoDia): ExitTransition {
    if (!configuracao.animado) return ExitTransition.None
    return slideOutVertically(tween(configuracao.duracaoEmMilissegundos)) { it }
}
