package com.chacara.diarias.telas.navegacao

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private const val DURACAO_TROCA_DE_ABA_MS = 200
private const val DURACAO_TELA_SOBREPOSTA_MS = 250

enum class TipoDeTransicaoDeTela {
    INSTANTANEA,
    DESVANECER,
    DESLIZAR_AVANCAR,
    DESLIZAR_VOLTAR,
}

data class TransicaoDeTela(
    val tipo: TipoDeTransicaoDeTela,
    val duracaoEmMilissegundos: Int,
)

fun escolherTransicaoDeTela(
    origem: RotaDoApp,
    destino: RotaDoApp,
    voltando: Boolean,
    reduzirAnimacoes: Boolean,
): TransicaoDeTela {
    if (reduzirAnimacoes) {
        return TransicaoDeTela(TipoDeTransicaoDeTela.INSTANTANEA, 0)
    }
    if (ehRotaRaiz(origem) && ehRotaRaiz(destino)) {
        return TransicaoDeTela(TipoDeTransicaoDeTela.DESVANECER, DURACAO_TROCA_DE_ABA_MS)
    }
    if (voltando) {
        return TransicaoDeTela(TipoDeTransicaoDeTela.DESLIZAR_VOLTAR, DURACAO_TELA_SOBREPOSTA_MS)
    }
    return TransicaoDeTela(TipoDeTransicaoDeTela.DESLIZAR_AVANCAR, DURACAO_TELA_SOBREPOSTA_MS)
}

fun animacoesReduzidasNoSistema(contexto: Context): Boolean {
    val escala = runCatching {
        Settings.Global.getFloat(
            contexto.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }.getOrDefault(1f)
    return escala == 0f
}

@Composable
fun ConteudoAnimadoDeRota(
    rotaAtual: RotaDoApp,
    voltando: Boolean,
    reduzirAnimacoes: Boolean = animacoesReduzidasNoSistema(LocalContext.current),
    conteudo: @Composable (RotaDoApp) -> Unit,
) {
    AnimatedContent(
        targetState = rotaAtual,
        transitionSpec = {
            transformacaoPara(
                escolherTransicaoDeTela(
                    origem = initialState,
                    destino = targetState,
                    voltando = voltando,
                    reduzirAnimacoes = reduzirAnimacoes,
                ),
            )
        },
        label = "transicaoDeTela",
    ) { rota ->
        conteudo(rota)
    }
}

private fun transformacaoPara(transicao: TransicaoDeTela): ContentTransform = when (transicao.tipo) {
    TipoDeTransicaoDeTela.INSTANTANEA -> EnterTransition.None togetherWith ExitTransition.None
    TipoDeTransicaoDeTela.DESVANECER -> fadeIn(tween(transicao.duracaoEmMilissegundos)) togetherWith
        fadeOut(tween(transicao.duracaoEmMilissegundos))
    TipoDeTransicaoDeTela.DESLIZAR_AVANCAR -> slideInHorizontally(tween(transicao.duracaoEmMilissegundos)) { it } togetherWith
        slideOutHorizontally(tween(transicao.duracaoEmMilissegundos)) { -it / 4 }
    TipoDeTransicaoDeTela.DESLIZAR_VOLTAR -> slideInHorizontally(tween(transicao.duracaoEmMilissegundos)) { -it / 4 } togetherWith
        slideOutHorizontally(tween(transicao.duracaoEmMilissegundos)) { it }
}

private fun ehRotaRaiz(rota: RotaDoApp): Boolean = when (rota) {
    RotaDoApp.Calendario,
    RotaDoApp.ListaDeClientes,
    RotaDoApp.ResumoFinanceiro,
    RotaDoApp.Configuracoes -> true
    else -> false
}
