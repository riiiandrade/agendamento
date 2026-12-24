package com.chacara.diarias.telas.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.R
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.telas.navegacao.animacoesReduzidasNoSistema
import com.chacara.diarias.telas.tema.CoresDoTema
import com.chacara.diarias.telas.tema.Espacamento
import com.chacara.diarias.telas.tema.TemaDoApp
import java.time.YearMonth

enum class AbaPrincipal(val rotulo: String, val icone: ImageVector) {
    CALENDARIO("Agendamentos", IconesDoApp.Calendario),
    CLIENTES("Clientes", IconesDoApp.Pessoa),
    FINANCEIRO("Financeiro", IconesDoApp.Financeiro),
    CONFIGURACOES("Configurações", IconesDoApp.Configuracoes),
}

data class EstiloDaBarraSuperior(
    val fundo: Color,
    val conteudo: Color,
)

fun estiloDaBarraSuperior(cores: CoresDoTema): EstiloDaBarraSuperior = EstiloDaBarraSuperior(
    fundo = cores.fundoTela,
    conteudo = cores.textoPrincipal,
)

@Composable
fun LogoDoApp(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo_app),
        contentDescription = "Logo do app",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(32.dp)
            .clip(TemaDoApp.formas.padrao),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabecalhoDeTela(
    titulo: String,
    aoVoltar: (() -> Unit)? = null,
    acoes: @Composable () -> Unit = {},
) {
    val estilo = estiloDaBarraSuperior(TemaDoApp.cores)
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = estilo.conteudo,
            )
        },
        navigationIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (aoVoltar != null) {
                    IconButton(onClick = aoVoltar) {
                        Icon(
                            imageVector = IconesDoApp.SetaEsquerda,
                            contentDescription = "Voltar",
                            tint = estilo.conteudo,
                        )
                    }
                    LogoDoApp()
                    return@Row
                }
                LogoDoApp(modifier = Modifier.padding(start = Espacamento.medio))
            }
        },
        actions = { acoes() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = estilo.fundo,
            scrolledContainerColor = estilo.fundo,
            navigationIconContentColor = estilo.conteudo,
            titleContentColor = estilo.conteudo,
            actionIconContentColor = estilo.conteudo,
        ),
    )
}

data class EstiloDaBarraInferior(
    val fundo: Color,
    val destaqueSelecionado: Color,
    val conteudoSelecionado: Color,
    val conteudoNaoSelecionado: Color,
)

fun estiloDaBarraInferior(cores: CoresDoTema): EstiloDaBarraInferior = EstiloDaBarraInferior(
    fundo = cores.fundoTela,
    destaqueSelecionado = cores.primariaSuave,
    conteudoSelecionado = cores.primaria,
    conteudoNaoSelecionado = cores.textoSecundario,
)

private const val DURACAO_DESLIZE_CAPSULA_MS = 250

data class ConfiguracaoDaCapsula(
    val animada: Boolean,
    val duracaoDeslizeMs: Int,
    val exibirOndaDeToque: Boolean,
)

fun configuracaoDaCapsula(reduzirAnimacoes: Boolean): ConfiguracaoDaCapsula {
    if (reduzirAnimacoes) {
        return ConfiguracaoDaCapsula(
            animada = false,
            duracaoDeslizeMs = 0,
            exibirOndaDeToque = false,
        )
    }
    return ConfiguracaoDaCapsula(
        animada = true,
        duracaoDeslizeMs = DURACAO_DESLIZE_CAPSULA_MS,
        exibirOndaDeToque = false,
    )
}

@Composable
fun BarraInferiorDeNavegacao(
    abaAtual: AbaPrincipal,
    aoSelecionarAba: (AbaPrincipal) -> Unit,
    reduzirAnimacoes: Boolean = animacoesReduzidasNoSistema(LocalContext.current),
    obterDiaAtual: () -> Int = { java.time.LocalDate.now().dayOfMonth },
) {
    val estilo = estiloDaBarraInferior(TemaDoApp.cores)
    val configuracao = configuracaoDaCapsula(reduzirAnimacoes)
    val abas = AbaPrincipal.entries
    val indiceSelecionado = abas.indexOf(abaAtual).coerceAtLeast(0)

    Surface(
        color = estilo.fundo,
        tonalElevation = 0.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .height(80.dp),
        ) {
            val larguraDaAba = maxWidth / abas.size
            val larguraDaCapsula = 64.dp
            val deslocamentoAlvo = (larguraDaAba * indiceSelecionado) + ((larguraDaAba - larguraDaCapsula) / 2)
            val deslocamentoX by animateDpAsState(
                targetValue = deslocamentoAlvo,
                animationSpec = especificacaoDeDeslize(configuracao),
                label = "deslocamentoCapsula",
            )

            Box(
                modifier = Modifier
                    .offset(x = deslocamentoX, y = 12.dp)
                    .width(larguraDaCapsula)
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(estilo.destaqueSelecionado)
                    .testTag("capsula_aba_selecionada"),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                abas.forEach { aba ->
                    ItemDaBarraInferior(
                        aba = aba,
                        selecionada = aba == abaAtual,
                        estilo = estilo,
                        configuracao = configuracao,
                        obterDiaAtual = obterDiaAtual,
                        aoSelecionar = { aoSelecionarAba(aba) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemDaBarraInferior(
    aba: AbaPrincipal,
    selecionada: Boolean,
    estilo: EstiloDaBarraInferior,
    configuracao: ConfiguracaoDaCapsula,
    obterDiaAtual: () -> Int,
    aoSelecionar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corConteudo by animateColorAsState(
        targetValue = if (selecionada) estilo.conteudoSelecionado else estilo.conteudoNaoSelecionado,
        animationSpec = especificacaoDeCor(configuracao),
        label = "corItemBarraInferior",
    )
    val fonteDeInteracao = remember { MutableInteractionSource() }
    var contadorDeToques by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .selectable(
                selected = selecionada,
                onClick = {
                    contadorDeToques += 1
                    aoSelecionar()
                },
                role = Role.Tab,
                interactionSource = fonteDeInteracao,
                indication = null,
            )
            .padding(top = 12.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Box(
            modifier = Modifier.height(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            IconeAnimadoDaAba(
                aba = aba,
                gatilho = contadorDeToques,
                cor = corConteudo,
                reduzirAnimacoes = !configuracao.animada,
                obterDiaAtual = obterDiaAtual,
            )
        }
        Spacer(modifier = Modifier.height(Espacamento.extraPequeno))
        Text(
            text = aba.rotulo,
            style = MaterialTheme.typography.labelSmall,
            color = corConteudo,
            maxLines = 1,
        )
    }
}

private fun especificacaoDeDeslize(configuracao: ConfiguracaoDaCapsula) =
    if (configuracao.animada) {
        tween<androidx.compose.ui.unit.Dp>(
            durationMillis = configuracao.duracaoDeslizeMs,
            easing = FastOutSlowInEasing,
        )
    } else {
        snap()
    }

private fun especificacaoDeCor(configuracao: ConfiguracaoDaCapsula) =
    if (configuracao.animada) {
        tween<Color>(
            durationMillis = configuracao.duracaoDeslizeMs,
            easing = FastOutSlowInEasing,
        )
    } else {
        snap()
    }

@Composable
fun CartaoPadrao(
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    val cores = TemaDoApp.cores
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemaDoApp.formas.cartao,
        colors = CardDefaults.cardColors(containerColor = cores.superficieCartao),
        border = BorderStroke(1.dp, cores.bordaSuave),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), content = conteudo)
    }
}

@Composable
fun EtiquetaDeStatus(
    status: StatusDePagamento,
    modifier: Modifier = Modifier,
) {
    val (texto, corFundo, corTexto) = visualDeStatus(status, TemaDoApp.cores)
    Box(
        modifier = modifier
            .clip(TemaDoApp.formas.pequena)
            .background(corFundo)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = corTexto,
        )
    }
}

@Composable
fun SeletorDeMes(
    mes: YearMonth,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = aoVoltarMes) {
            Icon(
                imageVector = IconesDoApp.SetaEsquerda,
                contentDescription = "Mês anterior",
                tint = cores.textoPrincipal,
            )
        }
        Text(
            text = FormatadorDeExibicao.mesEAno(mes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = cores.textoPrincipal,
        )
        IconButton(onClick = aoAvancarMes) {
            Icon(
                imageVector = IconesDoApp.SetaDireita,
                contentDescription = "Próximo mês",
                tint = cores.textoPrincipal,
            )
        }
    }
}

@Composable
fun FaixaDeErro(
    mensagem: String,
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(TemaDoApp.formas.media)
            .background(cores.erroFundo)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = cores.erroTexto,
        )
    }
}

private fun visualDeStatus(
    status: StatusDePagamento,
    cores: CoresDoTema,
): Triple<String, Color, Color> = when (status) {
    StatusDePagamento.PAGO -> Triple("Pago", cores.pagoFundo, cores.pagoTexto)
    StatusDePagamento.PENDENTE -> Triple("Pendente", cores.pendenteFundo, cores.pendenteTexto)
    StatusDePagamento.SEM_INFORMACAO -> Triple("Sem informação", cores.semInformacaoFundo, cores.semInformacaoTexto)
}
