package com.chacara.diarias.telas.bloqueio

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.chacara.diarias.estado.bloqueio.EstadoDoBloqueioDeDatas
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.FaixaDeErro
import com.chacara.diarias.telas.componentes.SeletorDeMes
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.AzulPrimarioSuave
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
private val MOTIVOS_RAPIDOS = listOf("Uso próprio", "Manutenção")
private const val DIAS_POR_SEMANA = 7

@Composable
fun TelaDeBloqueioDeDatas(
    estado: EstadoDoBloqueioDeDatas,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    aoAlternarData: (LocalDate) -> Unit,
    aoAtualizarMotivo: (String) -> Unit,
    aoConfirmar: () -> Unit,
    aoCancelar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FundoTela,
        topBar = {
            CabecalhoDeTela(
                titulo = "Bloquear datas",
                aoVoltar = aoCancelar,
            )
        },
        bottomBar = {
            AcoesInferioresDeBloqueio(
                aoCancelar = aoCancelar,
                aoConfirmar = aoConfirmar,
            )
        },
    ) { espacamentoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacamentoInterno)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CartaoPadrao {
                SeletorDeMes(
                    mes = estado.mesAtual,
                    aoVoltarMes = aoVoltarMes,
                    aoAvancarMes = aoAvancarMes,
                )
                Spacer(modifier = Modifier.height(8.dp))
                CabecalhoDiasDaSemana()
                Spacer(modifier = Modifier.height(8.dp))
                GradeDeSelecaoMensal(
                    mesAtual = estado.mesAtual,
                    dias = estado.diasDoMes,
                    datasSelecionadas = estado.datasSelecionadas,
                    aoAlternarData = aoAlternarData,
                )
            }
            SecaoDeMotivo(
                motivoAtual = estado.motivo,
                aoAtualizarMotivo = aoAtualizarMotivo,
            )
            estado.mensagemDeErro?.let { mensagem ->
                FaixaDeErro(mensagem = mensagem)
            }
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
private fun GradeDeSelecaoMensal(
    mesAtual: YearMonth,
    dias: Map<LocalDate, SituacaoDoDia>,
    datasSelecionadas: Set<LocalDate>,
    aoAlternarData: (LocalDate) -> Unit,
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
                    CelulaSelecionavel(
                        data = data,
                        situacao = dias[data] ?: SituacaoDoDia.LIVRE,
                        selecionado = data in datasSelecionadas,
                        aoClicar = { aoAlternarData(data) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CelulaSelecionavel(
    data: LocalDate,
    situacao: SituacaoDoDia,
    selecionado: Boolean,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (corFundo, corTexto) = coresDaCelula(situacao, selecionado)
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
private fun SecaoDeMotivo(
    motivoAtual: String,
    aoAtualizarMotivo: (String) -> Unit,
) {
    CartaoPadrao {
        Text(
            text = "Motivo (opcional)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MOTIVOS_RAPIDOS.forEach { motivoRapido ->
                FilterChip(
                    selected = motivoAtual == motivoRapido,
                    onClick = { aoAtualizarMotivo(motivoRapido) },
                    label = { Text(text = motivoRapido) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AzulPrimarioSuave,
                        selectedLabelColor = AzulPrimario,
                    ),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = motivoAtual,
            onValueChange = aoAtualizarMotivo,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Outro motivo") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
        )
    }
}

@Composable
private fun AcoesInferioresDeBloqueio(
    aoCancelar: () -> Unit,
    aoConfirmar: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SuperficieCartao)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = aoCancelar,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BordaSuave),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextoPrincipal),
        ) {
            Text(text = "Cancelar", fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = aoConfirmar,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulPrimario,
                contentColor = Color.White,
            ),
        ) {
            Text(text = "Bloquear", fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun coresDaCelula(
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
