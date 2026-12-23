package com.chacara.diarias.telas.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.telas.tema.AmareloPendenteFundo
import com.chacara.diarias.telas.tema.AmareloPendenteTexto
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.AzulPrimarioSuave
import com.chacara.diarias.telas.tema.BordaSuave
import com.chacara.diarias.telas.tema.CinzaSemInfoFundo
import com.chacara.diarias.telas.tema.CinzaSemInfoTexto
import com.chacara.diarias.telas.tema.SuperficieCartao
import com.chacara.diarias.telas.tema.TextoPrincipal
import com.chacara.diarias.telas.tema.TextoSecundario
import com.chacara.diarias.telas.tema.VerdeReservadoFundo
import com.chacara.diarias.telas.tema.VerdeReservadoTexto
import com.chacara.diarias.telas.tema.VermelhoBloqueadoFundo
import com.chacara.diarias.telas.tema.VermelhoBloqueadoTexto
import java.time.YearMonth

enum class AbaPrincipal(val rotulo: String, val icone: ImageVector) {
    CALENDARIO("Calendário", IconesDoApp.Calendario),
    CLIENTES("Clientes", IconesDoApp.Pessoa),
    FINANCEIRO("Financeiro", IconesDoApp.Financeiro),
    CONFIGURACOES("Configurações", IconesDoApp.Configuracoes),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabecalhoDeTela(
    titulo: String,
    aoVoltar: (() -> Unit)? = null,
    acoes: @Composable () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal,
            )
        },
        navigationIcon = {
            if (aoVoltar != null) {
                IconButton(onClick = aoVoltar) {
                    Icon(
                        imageVector = IconesDoApp.SetaEsquerda,
                        contentDescription = "Voltar",
                        tint = TextoPrincipal,
                    )
                }
            }
        },
        actions = { acoes() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = SuperficieCartao,
        ),
    )
}

@Composable
fun BarraInferiorDeNavegacao(
    abaAtual: AbaPrincipal,
    aoSelecionarAba: (AbaPrincipal) -> Unit,
) {
    NavigationBar(containerColor = SuperficieCartao, tonalElevation = 0.dp) {
        AbaPrincipal.entries.forEach { aba ->
            NavigationBarItem(
                selected = aba == abaAtual,
                onClick = { aoSelecionarAba(aba) },
                icon = { Icon(imageVector = aba.icone, contentDescription = aba.rotulo) },
                label = { Text(text = aba.rotulo, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AzulPrimario,
                    selectedTextColor = AzulPrimario,
                    indicatorColor = AzulPrimarioSuave,
                    unselectedIconColor = TextoSecundario,
                    unselectedTextColor = TextoSecundario,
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
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCartao),
        border = BorderStroke(1.dp, BordaSuave),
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
    val (texto, corFundo, corTexto) = visualDeStatus(status)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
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
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = aoVoltarMes) {
            Icon(
                imageVector = IconesDoApp.SetaEsquerda,
                contentDescription = "Mês anterior",
                tint = TextoPrincipal,
            )
        }
        Text(
            text = FormatadorDeExibicao.mesEAno(mes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal,
        )
        IconButton(onClick = aoAvancarMes) {
            Icon(
                imageVector = IconesDoApp.SetaDireita,
                contentDescription = "Próximo mês",
                tint = TextoPrincipal,
            )
        }
    }
}

@Composable
fun FaixaDeErro(
    mensagem: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(VermelhoBloqueadoFundo)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = VermelhoBloqueadoTexto,
        )
    }
}

private fun visualDeStatus(status: StatusDePagamento): Triple<String, Color, Color> = when (status) {
    StatusDePagamento.PAGO -> Triple("Pago", VerdeReservadoFundo, VerdeReservadoTexto)
    StatusDePagamento.PENDENTE -> Triple("Pendente", AmareloPendenteFundo, AmareloPendenteTexto)
    StatusDePagamento.SEM_INFORMACAO -> Triple("Sem informação", CinzaSemInfoFundo, CinzaSemInfoTexto)
}
