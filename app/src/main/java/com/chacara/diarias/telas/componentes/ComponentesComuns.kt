package com.chacara.diarias.telas.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.R
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.telas.tema.CoresDoTema
import com.chacara.diarias.telas.tema.Espacamento
import com.chacara.diarias.telas.tema.TemaDoApp
import java.time.YearMonth

enum class AbaPrincipal(val rotulo: String, val icone: ImageVector) {
    CALENDARIO("Calendário", IconesDoApp.Calendario),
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

@Composable
fun BarraInferiorDeNavegacao(
    abaAtual: AbaPrincipal,
    aoSelecionarAba: (AbaPrincipal) -> Unit,
) {
    val estilo = estiloDaBarraInferior(TemaDoApp.cores)
    NavigationBar(containerColor = estilo.fundo, tonalElevation = 0.dp) {
        AbaPrincipal.entries.forEach { aba ->
            NavigationBarItem(
                selected = aba == abaAtual,
                onClick = { aoSelecionarAba(aba) },
                icon = { Icon(imageVector = aba.icone, contentDescription = aba.rotulo) },
                label = { Text(text = aba.rotulo, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = estilo.conteudoSelecionado,
                    selectedTextColor = estilo.conteudoSelecionado,
                    indicatorColor = estilo.destaqueSelecionado,
                    unselectedIconColor = estilo.conteudoNaoSelecionado,
                    unselectedTextColor = estilo.conteudoNaoSelecionado,
                ),
            )
        }
    }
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
