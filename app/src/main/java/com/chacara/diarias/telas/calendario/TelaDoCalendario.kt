package com.chacara.diarias.telas.calendario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.calendario.EstadoDoCalendario
import com.chacara.diarias.estado.calendario.ItemDeReservaDoCalendario
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import com.chacara.diarias.telas.componentes.LogoDoApp
import com.chacara.diarias.telas.componentes.estiloDaBarraSuperior
import com.chacara.diarias.telas.tema.CoresDoTema
import com.chacara.diarias.telas.tema.Espacamento
import com.chacara.diarias.telas.tema.TemaDoApp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val INICIAIS_DIAS_DA_SEMANA = listOf("D", "S", "T", "Q", "Q", "S", "S")
private const val DIAS_POR_SEMANA = 7
private val FORMATADOR_DIA_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

@Composable
fun TelaDoCalendario(
    estado: EstadoDoCalendario,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    aoSelecionarDia: (LocalDate) -> Unit,
    aoNovaReserva: () -> Unit,
    aoBloquearDatas: () -> Unit,
    modifier: Modifier = Modifier,
    dataDeHoje: LocalDate = LocalDate.now(),
) {
    val cores = TemaDoApp.cores
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = cores.fundoTela,
        topBar = {
            CabecalhoDoCalendario(
                mesAtual = estado.mesAtual,
                aoVoltarMes = aoVoltarMes,
                aoAvancarMes = aoAvancarMes,
                aoBloquearDatas = aoBloquearDatas,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = aoNovaReserva,
                containerColor = cores.primaria,
                contentColor = cores.sobrePrimaria,
                shape = TemaDoApp.formas.padrao,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp,
                ),
                icon = {
                    Icon(
                        imageVector = IconesDoApp.Adicionar,
                        contentDescription = null,
                    )
                },
                text = {
                    Text(
                        text = "Nova reserva",
                        fontWeight = FontWeight.SemiBold,
                    )
                },
            )
        },
    ) { espacamentoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacamentoInterno)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CartaoPadrao {
                    CabecalhoDiasDaSemana()
                    Spacer(modifier = Modifier.height(8.dp))
                    GradeMensal(
                        mesAtual = estado.mesAtual,
                        dias = estado.dias,
                        diaSelecionado = estado.diaSelecionado,
                        dataDeHoje = dataDeHoje,
                        aoSelecionarDia = aoSelecionarDia,
                    )
                }
                LegendaDoCalendario()
                Spacer(modifier = Modifier.height(Espacamento.pequeno))
                ListaDeReservasDoCalendario(
                    diaSelecionado = estado.diaSelecionado,
                    reservas = estado.reservasExibidas,
                )
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CabecalhoDoCalendario(
    mesAtual: YearMonth,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    aoBloquearDatas: () -> Unit,
) {
    val estilo = estiloDaBarraSuperior(TemaDoApp.cores)
    CenterAlignedTopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = aoVoltarMes) {
                    Icon(
                        imageVector = IconesDoApp.SetaEsquerda,
                        contentDescription = "Mês anterior",
                        tint = estilo.conteudo,
                    )
                }
                Text(
                    text = FormatadorDeExibicao.mesEAno(mesAtual),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = estilo.conteudo,
                )
                IconButton(onClick = aoAvancarMes) {
                    Icon(
                        imageVector = IconesDoApp.SetaDireita,
                        contentDescription = "Próximo mês",
                        tint = estilo.conteudo,
                    )
                }
            }
        },
        navigationIcon = {
            LogoDoApp(modifier = Modifier.padding(start = Espacamento.medio))
        },
        actions = {
            IconButton(onClick = aoBloquearDatas) {
                Icon(
                    imageVector = IconesDoApp.Cadeado,
                    contentDescription = "Bloquear datas",
                    tint = estilo.conteudo,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = estilo.fundo,
            scrolledContainerColor = estilo.fundo,
            navigationIconContentColor = estilo.conteudo,
            titleContentColor = estilo.conteudo,
            actionIconContentColor = estilo.conteudo,
        ),
    )
}

@Composable
private fun CabecalhoDiasDaSemana() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        INICIAIS_DIAS_DA_SEMANA.forEach { inicial ->
            Text(
                text = inicial,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = TemaDoApp.cores.textoSecundario,
            )
        }
    }
}

@Composable
private fun GradeMensal(
    mesAtual: YearMonth,
    dias: Map<LocalDate, SituacaoDoDia>,
    diaSelecionado: LocalDate?,
    dataDeHoje: LocalDate,
    aoSelecionarDia: (LocalDate) -> Unit,
) {
    val semanas = montarSemanasDoMes(mesAtual)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        semanas.forEach { semana ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                semana.forEach { data ->
                    if (data == null) {
                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        return@forEach
                    }
                    CelulaDoDia(
                        data = data,
                        situacao = dias[data] ?: SituacaoDoDia.LIVRE,
                        selecionado = data == diaSelecionado,
                        ehHoje = data == dataDeHoje,
                        aoClicar = { aoSelecionarDia(data) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CelulaDoDia(
    data: LocalDate,
    situacao: SituacaoDoDia,
    selecionado: Boolean,
    ehHoje: Boolean,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    val forma = TemaDoApp.formas.padrao
    val estilo = estiloVisualDoDia(situacao, selecionado, ehHoje, cores)
    val modificadorComBorda = estilo.corDaBorda?.let { corDaBorda ->
        Modifier.border(width = 2.dp, color = corDaBorda, shape = forma)
    } ?: Modifier
    Box(
        modifier = modifier
            .testTag("dia_calendario_$data")
            .aspectRatio(1f)
            .clip(forma)
            .background(estilo.corFundo)
            .then(modificadorComBorda)
            .clickable(onClick = aoClicar),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = data.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Medium,
                color = estilo.corTexto,
            )
            if (estilo.exibirPontoReservado) {
                Box(
                    modifier = Modifier
                        .padding(top = Espacamento.extraPequeno)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(cores.reservadoTexto),
                )
            }
            if (estilo.exibirCadeado) {
                Icon(
                    imageVector = IconesDoApp.Cadeado,
                    contentDescription = null,
                    tint = estilo.corDoCadeado ?: cores.bloqueadoTexto,
                    modifier = Modifier
                        .size(12.dp)
                        .testTag("cadeado_dia_$data"),
                )
            }
        }
    }
}

@Composable
private fun LegendaDoCalendario() {
    val cores = TemaDoApp.cores
    val legendaBloqueado = estiloDaLegendaBloqueado(cores)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Espacamento.extraPequeno),
        horizontalArrangement = Arrangement.spacedBy(Espacamento.medio),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemDeLegenda(corFundo = cores.livreFundo, rotulo = "Livre")
        ItemDeLegenda(
            corFundo = cores.reservadoFundo,
            rotulo = "Reservado",
            corDoPonto = cores.reservadoTexto,
        )
        ItemDeLegenda(
            corFundo = legendaBloqueado.corFundo,
            rotulo = "Bloqueado",
            exibirCadeado = legendaBloqueado.exibirCadeado,
            corDoIcone = legendaBloqueado.corDoIcone,
            modifier = Modifier.testTag("legenda_bloqueado"),
            tagDoIcone = "cadeado_legenda_bloqueado",
        )
    }
}

@Composable
private fun ItemDeLegenda(
    corFundo: Color,
    rotulo: String,
    corDoPonto: Color? = null,
    exibirCadeado: Boolean = false,
    corDoIcone: Color = TemaDoApp.cores.textoSecundario,
    modifier: Modifier = Modifier,
    tagDoIcone: String? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(TemaDoApp.formas.padrao)
                .background(corFundo),
            contentAlignment = Alignment.Center,
        ) {
            if (corDoPonto != null) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(corDoPonto),
                )
            }
            if (exibirCadeado) {
                val modificadorIcone = tagDoIcone?.let { Modifier.testTag(it) } ?: Modifier
                Icon(
                    imageVector = IconesDoApp.Cadeado,
                    contentDescription = null,
                    tint = corDoIcone,
                    modifier = Modifier
                        .size(10.dp)
                        .then(modificadorIcone),
                )
            }
        }
        Spacer(modifier = Modifier.width(Espacamento.pequeno))
        Text(
            text = rotulo,
            style = MaterialTheme.typography.labelMedium,
            color = TemaDoApp.cores.textoSecundario,
        )
    }
}

data class EstiloVisualDoDia(
    val corFundo: Color,
    val corTexto: Color,
    val corDaBorda: Color?,
    val exibirCadeado: Boolean,
    val corDoCadeado: Color?,
    val exibirPontoReservado: Boolean,
)

data class EstiloDaLegendaBloqueado(
    val corFundo: Color,
    val corDoIcone: Color,
    val exibirCadeado: Boolean,
)

fun estiloVisualDoDia(
    situacao: SituacaoDoDia,
    selecionado: Boolean,
    ehHoje: Boolean,
    cores: CoresDoTema,
): EstiloVisualDoDia {
    val (corFundo, corTexto) = coresDoDia(situacao, selecionado, cores)
    val exibirCadeado = situacao == SituacaoDoDia.BLOQUEADO && !selecionado
    val exibirPontoReservado = situacao == SituacaoDoDia.RESERVADO && !selecionado
    return EstiloVisualDoDia(
        corFundo = corFundo,
        corTexto = corTexto,
        corDaBorda = if (ehHoje) cores.hojeBorda else null,
        exibirCadeado = exibirCadeado,
        corDoCadeado = if (exibirCadeado) cores.bloqueadoTexto else null,
        exibirPontoReservado = exibirPontoReservado,
    )
}

fun estiloDaLegendaBloqueado(cores: CoresDoTema): EstiloDaLegendaBloqueado =
    EstiloDaLegendaBloqueado(
        corFundo = cores.bloqueadoFundo,
        corDoIcone = cores.bloqueadoTexto,
        exibirCadeado = true,
    )

data class EstiloDaListaDeReservas(
    val temCaixa: Boolean,
    val temFundo: Boolean,
)

fun estiloDaListaDeReservasDoCalendario(): EstiloDaListaDeReservas =
    EstiloDaListaDeReservas(
        temCaixa = false,
        temFundo = false,
    )

fun tituloDaListaDeReservas(diaSelecionado: LocalDate?): String {
    if (diaSelecionado != null) {
        return "Reservas do dia ${FORMATADOR_DIA_MES.format(diaSelecionado)}"
    }
    return "Reservas do mês"
}

@Composable
private fun ListaDeReservasDoCalendario(
    diaSelecionado: LocalDate?,
    reservas: List<ItemDeReservaDoCalendario>,
) {
    val cores = TemaDoApp.cores
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lista_reservas_calendario"),
        verticalArrangement = Arrangement.spacedBy(Espacamento.medio),
    ) {
        Text(
            text = tituloDaListaDeReservas(diaSelecionado),
            style = MaterialTheme.typography.titleSmall,
            color = cores.textoPrincipal,
        )
        if (reservas.isEmpty()) {
            val mensagemVazia = if (diaSelecionado != null) {
                "Nenhuma reserva neste dia"
            } else {
                "Nenhuma reserva neste mês"
            }
            Text(
                text = mensagemVazia,
                style = MaterialTheme.typography.bodySmall,
                color = cores.textoSecundario,
            )
            return
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Espacamento.medio),
        ) {
            reservas.forEach { reserva ->
                LinhaDeReservaDoCalendario(reserva = reserva)
            }
        }
    }
}

@Composable
private fun LinhaDeReservaDoCalendario(reserva: ItemDeReservaDoCalendario) {
    val cores = TemaDoApp.cores
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Espacamento.extraPequeno),
    ) {
        Text(
            text = reserva.nomeDoCliente,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = cores.textoPrincipal,
        )
        Text(
            text = reserva.periodoTexto,
            style = MaterialTheme.typography.bodySmall,
            color = cores.textoSecundario,
        )
    }
}

private fun coresDoDia(
    situacao: SituacaoDoDia,
    selecionado: Boolean,
    cores: CoresDoTema,
): Pair<Color, Color> {
    if (selecionado) return cores.primaria to cores.sobrePrimaria
    return when (situacao) {
        SituacaoDoDia.RESERVADO -> cores.reservadoFundo to cores.reservadoTexto
        SituacaoDoDia.BLOQUEADO -> cores.bloqueadoFundo to cores.bloqueadoTexto
        SituacaoDoDia.LIVRE -> cores.livreFundo to cores.livreTexto
    }
}

private fun montarSemanasDoMes(mes: YearMonth): List<List<LocalDate?>> {
    val deslocamentoInicial = mes.atDay(1).dayOfWeek.value % DIAS_POR_SEMANA
    val celulas = buildList {
        repeat(deslocamentoInicial) { add(null) }
        for (dia in 1..mes.lengthOfMonth()) {
            add(mes.atDay(dia))
        }
        val restante = size % DIAS_POR_SEMANA
        if (restante != 0) {
            repeat(DIAS_POR_SEMANA - restante) { add(null) }
        }
    }
    return celulas.chunked(DIAS_POR_SEMANA)
}
