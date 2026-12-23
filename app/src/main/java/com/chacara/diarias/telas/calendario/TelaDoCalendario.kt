package com.chacara.diarias.telas.calendario

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.calendario.EstadoDoCalendario
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.SeletorDeMes
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.BordaSuave
import com.chacara.diarias.telas.tema.FundoTela
import com.chacara.diarias.telas.tema.SuperficieCartao
import com.chacara.diarias.telas.tema.TextoPrincipal
import com.chacara.diarias.telas.tema.TextoSecundario
import com.chacara.diarias.telas.tema.VerdeReservadoFundo
import com.chacara.diarias.telas.tema.VerdeReservadoTexto
import com.chacara.diarias.telas.tema.VermelhoBloqueadoFundo
import com.chacara.diarias.telas.tema.VermelhoBloqueadoTexto
import java.time.LocalDate
import java.time.YearMonth

private val INICIAIS_DIAS_DA_SEMANA = listOf("D", "S", "T", "Q", "Q", "S", "S")
private const val DIAS_POR_SEMANA = 7

@Composable
fun TelaDoCalendario(
    estado: EstadoDoCalendario,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    aoSelecionarDia: (LocalDate) -> Unit,
    aoNovaReserva: () -> Unit,
    aoBloquearDatas: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FundoTela,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = aoNovaReserva,
                containerColor = AzulPrimario,
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp),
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
            CabecalhoDoCalendario(
                mesAtual = estado.mesAtual,
                aoVoltarMes = aoVoltarMes,
                aoAvancarMes = aoAvancarMes,
                aoBloquearDatas = aoBloquearDatas,
            )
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
                        aoSelecionarDia = aoSelecionarDia,
                    )
                }
                LegendaDoCalendario()
            }
        }
    }
}

@Composable
private fun CabecalhoDoCalendario(
    mesAtual: YearMonth,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    aoBloquearDatas: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SuperficieCartao)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SeletorDeMes(
            mes = mesAtual,
            aoVoltarMes = aoVoltarMes,
            aoAvancarMes = aoAvancarMes,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = aoBloquearDatas) {
            Icon(
                imageVector = IconesDoApp.Cadeado,
                contentDescription = "Bloquear datas",
                tint = TextoPrincipal,
            )
        }
    }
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
                color = TextoSecundario,
            )
        }
    }
}

@Composable
private fun GradeMensal(
    mesAtual: YearMonth,
    dias: Map<LocalDate, SituacaoDoDia>,
    diaSelecionado: LocalDate?,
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
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (corFundo, corTexto) = coresDoDia(situacao, selecionado)
    val exibirCadeado = situacao == SituacaoDoDia.BLOQUEADO && !selecionado
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(corFundo)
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
                color = corTexto,
            )
            if (exibirCadeado) {
                Icon(
                    imageVector = IconesDoApp.Cadeado,
                    contentDescription = null,
                    tint = VermelhoBloqueadoTexto,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

@Composable
private fun LegendaDoCalendario() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemDeLegenda(cor = BordaSuave, rotulo = "Livre")
        ItemDeLegenda(cor = VerdeReservadoFundo, rotulo = "Reservado")
        ItemDeLegenda(cor = VermelhoBloqueadoFundo, rotulo = "Bloqueado")
    }
}

@Composable
private fun ItemDeLegenda(
    cor: Color,
    rotulo: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(cor),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = rotulo,
            style = MaterialTheme.typography.labelMedium,
            color = TextoSecundario,
        )
    }
}

private fun coresDoDia(
    situacao: SituacaoDoDia,
    selecionado: Boolean,
): Pair<Color, Color> {
    if (selecionado) return AzulPrimario to Color.White
    return when (situacao) {
        SituacaoDoDia.RESERVADO -> VerdeReservadoFundo to VerdeReservadoTexto
        SituacaoDoDia.BLOQUEADO -> VermelhoBloqueadoFundo to VermelhoBloqueadoTexto
        SituacaoDoDia.LIVRE -> Color.Transparent to TextoPrincipal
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
