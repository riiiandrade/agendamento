package com.chacara.diarias.telas.resumo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.resumo.EstadoDoResumoFinanceiro
import com.chacara.diarias.estado.resumo.ItemDeReservaDoResumo
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.EtiquetaDeStatus
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import com.chacara.diarias.telas.componentes.SeletorDeMes
import com.chacara.diarias.telas.tema.AmareloPendenteFundo
import com.chacara.diarias.telas.tema.AmareloPendenteTexto
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.CinzaSemInfoTexto
import com.chacara.diarias.telas.tema.FundoTela
import com.chacara.diarias.telas.tema.TextoPrincipal
import com.chacara.diarias.telas.tema.TextoSecundario
import com.chacara.diarias.telas.tema.VerdeReservadoTexto

@Composable
fun TelaDoResumoFinanceiro(
    estado: EstadoDoResumoFinanceiro,
    aoVoltarMes: () -> Unit,
    aoAvancarMes: () -> Unit,
    aoAbrirReserva: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FundoTela),
    ) {
        CabecalhoDeTela(titulo = "Resumo financeiro")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SeletorDeMes(
                    mes = estado.mesAtual,
                    aoVoltarMes = aoVoltarMes,
                    aoAvancarMes = aoAvancarMes,
                )
            }
            item {
                CartaoDeIndicador(
                    titulo = "Total Recebido",
                    valor = FormatadorDeExibicao.moeda(estado.resumo.totalRecebido),
                    corDoValor = VerdeReservadoTexto,
                )
            }
            item {
                CartaoDeIndicador(
                    titulo = "Saldo a Receber",
                    valor = FormatadorDeExibicao.moeda(estado.resumo.saldoAReceber),
                    corDoValor = AmareloPendenteTexto,
                )
            }
            item {
                CartaoDeIndicador(
                    titulo = "Dias Alugados",
                    valor = "${estado.resumo.diasAlugados} dias",
                    corDoValor = AzulPrimario,
                )
            }
            if (estado.resumo.reservasSemInformacao > 0) {
                item {
                    AvisoDeReservasSemInformacao(quantidade = estado.resumo.reservasSemInformacao)
                }
            }
            item {
                Text(
                    text = "Reservas do mês",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (estado.reservasDoMes.isEmpty()) {
                item {
                    Text(
                        text = "Nenhuma reserva neste mês.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                    )
                }
            }
            items(items = estado.reservasDoMes, key = { it.id }) { item ->
                CartaoDeReservaDoMes(
                    item = item,
                    aoClicar = { aoAbrirReserva(item.id) },
                )
            }
        }
    }
}

@Composable
private fun CartaoDeIndicador(
    titulo: String,
    valor: String,
    corDoValor: Color,
) {
    CartaoPadrao {
        Text(
            text = titulo,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = valor,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = corDoValor,
        )
    }
}

@Composable
private fun AvisoDeReservasSemInformacao(quantidade: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AmareloPendenteFundo)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = "$quantidade reserva(s) sem informação de pagamento.",
            style = MaterialTheme.typography.bodySmall,
            color = AmareloPendenteTexto,
        )
    }
}

@Composable
private fun CartaoDeReservaDoMes(
    item: ItemDeReservaDoResumo,
    aoClicar: () -> Unit,
) {
    CartaoPadrao(
        modifier = Modifier.clickable(onClick = aoClicar),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.nomeDoCliente,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                )
                Text(
                    text = FormatadorDeExibicao.moeda(item.valorTotal),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = corDoValorPorStatus(item.status),
                )
                Text(
                    text = item.periodoTexto,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                )
            }
            EtiquetaDeStatus(status = item.status)
        }
    }
}

private fun corDoValorPorStatus(status: StatusDePagamento): Color = when (status) {
    StatusDePagamento.PAGO -> VerdeReservadoTexto
    StatusDePagamento.PENDENTE -> AmareloPendenteTexto
    StatusDePagamento.SEM_INFORMACAO -> CinzaSemInfoTexto
}
